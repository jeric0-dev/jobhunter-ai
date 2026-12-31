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


    public Map<String,Object> search(Map<String,Object> criteria) {
        String role = String.valueOf(criteria.getOrDefault("role", "")).trim();
        String location = String.valueOf(criteria.getOrDefault("location", "")).trim();
        int minExperience = parseInt(criteria.get("minExperience"), 0);
        int maxExperience = parseInt(criteria.get("maxExperience"), 99);
        int freshnessDays = parseInt(criteria.get("freshnessDays"), 30);
        if (role.isBlank()) throw new IllegalArgumentException("Job role is required.");
        if (minExperience < 0 || maxExperience < minExperience)
            throw new IllegalArgumentException("Experience range is invalid.");

        Map<String,Object> discovery = discover();
        List<Map<String,Object>> all = jdbc.queryForList("""
            SELECT * FROM jobs WHERE deleted_at IS NULL AND archived_at IS NULL
            ORDER BY match_score DESC NULLS LAST, discovered_at DESC LIMIT 2000
            """);
        String[] tokens = role.toLowerCase(Locale.ROOT).split("[^a-z0-9+#.]+");
        List<Map<String,Object>> filtered = all.stream().filter(j -> {
            String title = Objects.toString(j.get("title"), "").toLowerCase(Locale.ROOT);
            String description = Objects.toString(j.get("description"), "").toLowerCase(Locale.ROOT);
            Set<String> generic = Set.of("senior","junior","engineer","developer","analyst","manager","lead","associate");
            List<String> specific = Arrays.stream(tokens).filter(t -> t.length() > 2 && !generic.contains(t)).toList();
            boolean roleMatch = specific.isEmpty()
                ? Arrays.stream(tokens).filter(t -> t.length() > 2).anyMatch(t -> title.contains(t) || description.contains(t))
                : specific.stream().anyMatch(title::contains);
            if (!roleMatch) return false;
            String jobLocation = Objects.toString(j.get("location"), "").toLowerCase(Locale.ROOT);
            if (!location.isBlank() && !jobLocation.isBlank()
                && !jobLocation.contains(location.toLowerCase(Locale.ROOT))
                && !(location.equalsIgnoreCase("India") && jobLocation.contains("remote"))) return false;
            String exp = Objects.toString(j.get("experience_text"), "");
            var matcher = java.util.regex.Pattern.compile("(\\d+)\\s*[-to]+\\s*(\\d+)\\s*(?:years|yrs)", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(exp);
            if (matcher.find()) {
                int low = Integer.parseInt(matcher.group(1)), high = Integer.parseInt(matcher.group(2));
                if (high < minExperience || low > maxExperience) return false;
            } else {
                var single = java.util.regex.Pattern.compile("(\\d+)\\s*\\+?\\s*(?:years|yrs)", java.util.regex.Pattern.CASE_INSENSITIVE).matcher(exp);
                if (single.find()) {
                    int years = Integer.parseInt(single.group(1));
                    if (years < minExperience || years > maxExperience) return false;
                }
            }
            if (freshnessDays > 0) {
                Object date = j.get("posted_at") != null ? j.get("posted_at") : j.get("discovered_at");
                if (date instanceof java.time.OffsetDateTime odt &&
                    odt.isBefore(java.time.OffsetDateTime.now().minusDays(freshnessDays))) return false;
                if (date instanceof java.sql.Timestamp ts &&
                    ts.toInstant().isBefore(java.time.Instant.now().minusSeconds(freshnessDays * 86400L))) return false;
            }
            return true;
        }).toList();

        String encodedRole = java.net.URLEncoder.encode(role, java.nio.charset.StandardCharsets.UTF_8);
        String encodedLocation = java.net.URLEncoder.encode(location, java.nio.charset.StandardCharsets.UTF_8);
        Map<String,String> external = Map.of(
            "linkedin", "https://www.linkedin.com/jobs/search/?keywords=" + encodedRole + "&location=" + encodedLocation,
            "naukri", "https://www.naukri.com/" + role.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-") +
                "-jobs-in-" + location.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+","-")
        );
        return Map.of("criteria", Map.of("role", role, "location", location,
                "minExperience", minExperience, "maxExperience", maxExperience, "freshnessDays", freshnessDays),
            "count", filtered.size(), "jobs", filtered, "discovery", discovery, "externalSearches", external,
            "notice", "LinkedIn and Naukri links open their own search pages; restricted listings are not scraped.");
    }

    private int parseInt(Object value, int fallback) {
        if (value == null) return fallback;
        try { return Integer.parseInt(String.valueOf(value)); }
        catch (NumberFormatException ex) { return fallback; }
    }

    private int discoverGreenhouse(String board) {
        JsonNode root=http.get().uri("https://boards-api.greenhouse.io/v1/boards/{board}/jobs?content=true", board).retrieve().body(JsonNode.class);
        int count=0;
        for (JsonNode j : root.path("jobs")) {
            String id=j.path("id").asText();
            String title=j.path("title").asText("Role");
            String url=j.path("absolute_url").asText("");
            String location=j.path("location").path("name").asText("");
            String description=j.path("content").asText("");
            if (!url.isBlank()) {
                importJob(new JobImportRequest("GREENHOUSE",id,title,board,location,null,url,stripHtml(description),null,null));
                String updated = j.path("updated_at").asText("");
                if (!updated.isBlank()) {
                    try { jdbc.update("UPDATE jobs SET posted_at=? WHERE source='GREENHOUSE' AND external_id=?",
                        java.sql.Timestamp.from(java.time.Instant.parse(updated)), id); } catch (Exception ignored) { }
                }
                count++;
            }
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
            if (!url.isBlank()) {
                importJob(new JobImportRequest("LEVER",id,title,site,location,null,url,desc,null,null));
                if (j.hasNonNull("createdAt")) {
                    try { jdbc.update("UPDATE jobs SET posted_at=? WHERE source='LEVER' AND external_id=?",
                        new java.sql.Timestamp(j.path("createdAt").asLong()), id); } catch (Exception ignored) { }
                }
                count++;
            }
        }
        return count;
    }

    private List<String> split(String value) {
        if (value==null || value.isBlank()) return List.of();
        return Arrays.stream(value.split(",")).map(String::trim).filter(s -> !s.isBlank()).toList();
    }
    private String stripHtml(String s) { return s==null ? "" : s.replaceAll("(?is)<script.*?</script>"," ").replaceAll("(?is)<style.*?</style>"," ").replaceAll("<[^>]+>"," ").replaceAll("&nbsp;"," ").replaceAll("&amp;","&").replaceAll("\\s+"," ").trim(); }
}
