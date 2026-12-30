package com.jobhunter.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobhunter.dto.JobImportRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class JobService {
    private final JdbcTemplate jdbc;
    private final RestClient http;
    private final ObjectMapper mapper = new ObjectMapper();
    @Value("${app.greenhouse-boards:}") private String greenhouseBoards;
    @Value("${app.lever-sites:}") private String leverSites;

    public JobService(JdbcTemplate jdbc, RestClient http) { this.jdbc=jdbc; this.http=http; }

    public List<Map<String,Object>> list(String recommendation) {
        if (recommendation == null || recommendation.isBlank())
            return jdbc.queryForList("SELECT * FROM jobs WHERE deleted_at IS NULL AND archived_at IS NULL ORDER BY match_score DESC NULLS LAST, discovered_at DESC LIMIT 500");
        return jdbc.queryForList("SELECT * FROM jobs WHERE deleted_at IS NULL AND archived_at IS NULL AND recommendation = ? ORDER BY match_score DESC NULLS LAST", recommendation.toUpperCase());
    }


    public Map<String,Object> update(UUID id, Map<String,Object> r) {
        int changed=jdbc.update("""
          UPDATE jobs SET title=COALESCE(?,title),company=COALESCE(?,company),location=COALESCE(?,location),
          work_mode=COALESCE(?,work_mode),url=COALESCE(?,url),description=COALESCE(?,description),salary_text=COALESCE(?,salary_text),
          experience_text=COALESCE(?,experience_text),updated_at=now() WHERE id=? AND deleted_at IS NULL""",
          r.get("title"),r.get("company"),r.get("location"),r.get("workMode"),r.get("url"),r.get("description"),r.get("salary"),r.get("experience"),id);
        if(changed==0) throw new NoSuchElementException("Job not found");
        return jdbc.queryForMap("SELECT * FROM jobs WHERE id=?",id);
    }
    public void delete(UUID id) {
        int changed=jdbc.update("UPDATE jobs SET deleted_at=now(),updated_at=now() WHERE id=? AND deleted_at IS NULL",id);
        if(changed==0) throw new NoSuchElementException("Job not found");
    }
    public int deleteSelected(List<UUID> ids) {
        if(ids==null || ids.isEmpty()) return 0;
        int total=0; for(UUID id:ids) total+=jdbc.update("UPDATE jobs SET deleted_at=now(),updated_at=now() WHERE id=? AND deleted_at IS NULL",id); return total;
    }
    public int clearAll() { return jdbc.update("UPDATE jobs SET deleted_at=now(),updated_at=now() WHERE deleted_at IS NULL"); }
    public Map<String,Object> archive(UUID id) {
        int changed=jdbc.update("UPDATE jobs SET archived_at=now(),updated_at=now() WHERE id=? AND deleted_at IS NULL",id);
        if(changed==0) throw new NoSuchElementException("Job not found");
        return jdbc.queryForMap("SELECT * FROM jobs WHERE id=?",id);
    }

    public Map<String,Object> importJob(JobImportRequest r) {
        String source=r.source().toUpperCase();
        String externalId=(r.externalId()==null || r.externalId().isBlank()) ? r.url() : r.externalId();
        jdbc.update("""
          INSERT INTO jobs(source,external_id,title,company,location,work_mode,url,description,salary_text,experience_text)
          VALUES (?,?,?,?,?,?,?,?,?,?)
          ON CONFLICT(source,external_id) DO UPDATE SET title=EXCLUDED.title, company=EXCLUDED.company,
          location=EXCLUDED.location, work_mode=EXCLUDED.work_mode, url=EXCLUDED.url,
          description=EXCLUDED.description, salary_text=EXCLUDED.salary_text, experience_text=EXCLUDED.experience_text,
          updated_at=now()
          """, source, externalId, r.title(), r.company(), r.location(), r.workMode(), r.url(), r.description(), r.salary(), r.experience());
        return jdbc.queryForMap("SELECT * FROM jobs WHERE source=? AND external_id=?", source, externalId);
    }

    public Map<String,Object> discover() {
        int greenhouse=0, lever=0, errors=0;
        for (String board : split(greenhouseBoards)) {
            try { greenhouse += discoverGreenhouse(board); } catch (Exception e) { errors++; }
        }
        for (String site : split(leverSites)) {
            try { lever += discoverLever(site); } catch (Exception e) { errors++; }
        }
        return Map.of("greenhouseImported",greenhouse,"leverImported",lever,"errors",errors,
          "message", "Only configured public ATS boards are queried. Add LinkedIn/Naukri/Indeed alert jobs through the import form.");
    }

    private int discoverGreenhouse(String board) {
        JsonNode root=http.get().uri("https://boards-api.greenhouse.io/v1/boards/{board}/jobs?content=true", board).retrieve().body(JsonNode.class);
        int count=0;
        for (JsonNode j : root.path("jobs")) {
            String id=j.path("id").asText();
            String title=j.path("title").asText("Java role");
            String url=j.path("absolute_url").asText("");
            String location=j.path("location").path("name").asText("");
            String description=j.path("content").asText("");
            if (!url.isBlank()) { importJob(new JobImportRequest("GREENHOUSE",id,title,board,location,null,url,stripHtml(description),null,null)); count++; }
        }
        return count;
    }

    private int discoverLever(String site) {
        JsonNode root=http.get().uri("https://api.lever.co/v0/postings/{site}?mode=json", site).retrieve().body(JsonNode.class);
        int count=0;
        if (root != null && root.isArray()) for (JsonNode j : root) {
            String id=j.path("id").asText(); String url=j.path("hostedUrl").asText("");
            String title=j.path("text").asText("Role");
            String location=j.path("categories").path("location").asText("");
            String desc=j.path("descriptionPlain").asText("");
            if (!url.isBlank()) { importJob(new JobImportRequest("LEVER",id,title,site,location,null,url,desc,null,null)); count++; }
        }
        return count;
    }

    private List<String> split(String value) {
        if (value==null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(",")).map(String::trim).filter(s -> !s.isBlank()).toList();
    }
    private String stripHtml(String s) { return s==null ? "" : s.replaceAll("(?is)<script.*?</script>"," ").replaceAll("(?is)<style.*?</style>"," ").replaceAll("<[^>]+>"," ").replaceAll("&nbsp;"," ").replaceAll("&amp;","&").replaceAll("\\s+"," ").trim(); }
}
