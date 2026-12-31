package com.jobhunter.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class MatchingService {
    private final JdbcTemplate jdbc;
    private static final List<String> SKILL_CATALOG = List.of(
        "java","spring boot","microservices","rest api","kafka","postgresql","mysql","maven","docker","kubernetes","aws","git",
        "python","javascript","typescript","react","angular","node.js","express","php","laravel","codeigniter",
        "c#",".net","asp.net","azure","google cloud","gcp","linux","bash","terraform","jenkins","github actions",
        "mongodb","redis","oracle","sql server","elasticsearch","rabbitmq","graphql","html","css","tailwind",
        "machine learning","data science","pandas","numpy","power bi","tableau","excel","selenium","playwright",
        "manual testing","automation testing","qa","jira","scrum","agile","product management","project management",
        "salesforce","sap","business analysis","figma","ui/ux","flutter","react native","swift","kotlin","go","rust"
    );

    public MatchingService(JdbcTemplate jdbc) { this.jdbc=jdbc; }

    public Map<String,Object> run() {
        String resume = jdbc.query("SELECT content_text FROM resume_versions WHERE is_master=true ORDER BY updated_at DESC LIMIT 1",
            rs -> rs.next() ? Objects.toString(rs.getString(1),"") : "");
        Set<String> candidateSkills = new HashSet<>();
        if (resume != null && !resume.isBlank()) {
            String r = resume.toLowerCase(Locale.ROOT);
            for (String skill : SKILL_CATALOG) if (containsSkill(r, skill)) candidateSkills.add(skill);
        }
        if (candidateSkills.isEmpty()) {
            for (Map<String,Object> row : jdbc.queryForList(
                    "SELECT skill FROM candidate_skills WHERE profile_id=(SELECT id FROM candidate_profile ORDER BY id LIMIT 1)")) {
                candidateSkills.add(String.valueOf(row.get("skill")).toLowerCase(Locale.ROOT));
            }
        }
        if (candidateSkills.isEmpty()) candidateSkills.addAll(List.of("java","spring boot","microservices","rest api"));

        Map<String,Object> profile = jdbc.queryForMap(
            "SELECT current_title,experience_years,expected_ctc_min_lpa,expected_ctc_max_lpa,preferred_locations FROM candidate_profile ORDER BY id LIMIT 1");
        List<Map<String,Object>> jobs=jdbc.queryForList(
            "SELECT id,title,description,location,salary_text,experience_text FROM jobs WHERE deleted_at IS NULL AND archived_at IS NULL");
        int processed=0, shortlisted=0;
        for (Map<String,Object> job:jobs) {
            String text=(Objects.toString(job.get("title"),"")+" "+Objects.toString(job.get("description"),"")).toLowerCase(Locale.ROOT);
            long hits=candidateSkills.stream().filter(skill -> containsSkill(text, skill)).count();
            int skill=(int)Math.round((hits/(double)Math.max(1,candidateSkills.size()))*40);
            int experience=experienceScore(Objects.toString(job.get("experience_text"),"")+" "+text,
                ((Number)profile.get("experience_years")).doubleValue());
            int salary=salaryScore(Objects.toString(job.get("salary_text"),""),
                ((Number)profile.get("expected_ctc_min_lpa")).doubleValue(),
                ((Number)profile.get("expected_ctc_max_lpa")).doubleValue());
            int location=locationScore(Objects.toString(job.get("location"),""),Objects.toString(profile.get("preferred_locations"),""));
            int role=roleScore(Objects.toString(job.get("title"),""),Objects.toString(profile.get("current_title"),""),Objects.toString(resume,""));
            int total=Math.min(100,skill+experience+salary+location+role);
            String rec=total>=80?"SHORTLISTED":total>=65?"REVIEW":"LOW_MATCH";
            String breakdown=String.format(Locale.ROOT,"{\"skills\":%d,\"experience\":%d,\"salary\":%d,\"location\":%d,\"role\":%d}",skill,experience,salary,location,role);
            jdbc.update("UPDATE jobs SET match_score=?,match_breakdown=?::jsonb,recommendation=?,updated_at=now() WHERE id=?",total,breakdown,rec,job.get("id"));
            processed++; if ("SHORTLISTED".equals(rec)) shortlisted++;
        }
        return Map.of("processed",processed,"shortlisted",shortlisted,"skillsUsed",candidateSkills.size(),
            "message","Resume/profile-driven baseline score. Review every job description and verify the facts.");
    }

    private int experienceScore(String s,double candidateYears) {
        var m=Pattern.compile("(\\d+)\\s*\\+?\\s*(?:years|yrs)").matcher(s.toLowerCase(Locale.ROOT));
        if (!m.find()) return 12;
        int required=Integer.parseInt(m.group(1));
        return candidateYears>=required?20:(candidateYears+1>=required?12:3);
    }
    private int salaryScore(String s,double min,double max) {
        if (s==null || s.isBlank()) return 8;
        String x=s.toLowerCase(Locale.ROOT).replace(",","");
        var m=Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(?:-|to)\\s*(\\d+(?:\\.\\d+)?)").matcher(x);
        if (m.find()) { double lo=Double.parseDouble(m.group(1)), hi=Double.parseDouble(m.group(2)); return hi>=min && lo<=max?15:hi>=min*0.8?8:2; }
        return 8;
    }
    private int locationScore(String s,String preferred) {
        String x=s.toLowerCase(Locale.ROOT);
        if (x.isBlank()) return 8;
        return Arrays.stream(preferred.toLowerCase(Locale.ROOT).split("[,;]"))
            .map(String::trim).filter(t->!t.isBlank()).anyMatch(t->x.contains(t)) || x.contains("remote") ? 15 : 5;
    }
    private int roleScore(String jobTitle,String candidateTitle,String resume) {
        String title=jobTitle.toLowerCase(Locale.ROOT);
        String candidateSource = resume.isBlank() ? candidateTitle.toLowerCase(Locale.ROOT) : resume.toLowerCase(Locale.ROOT);
        Set<String> terms=new HashSet<>(Arrays.asList(title.split("[^a-z0-9+#.]+")));
        long hits=terms.stream().filter(x->x.length()>2 && containsSkill(candidateSource,x)).count();
        return hits>0?15:5;
    }

    private boolean containsSkill(String text,String skill) {
        String pattern = "(?i)(?<![a-z0-9])" + Pattern.quote(skill) + "(?![a-z0-9])";
        return Pattern.compile(pattern).matcher(text).find();
    }
}
