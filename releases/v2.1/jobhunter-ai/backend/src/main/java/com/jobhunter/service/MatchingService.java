package com.jobhunter.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class MatchingService {
    private final JdbcTemplate jdbc;
    private static final List<String> SKILLS=List.of("java","spring boot","microservices","rest api","kafka","postgresql","mysql","maven","docker","kubernetes","aws","git");
    public MatchingService(JdbcTemplate jdbc) { this.jdbc=jdbc; }

    public Map<String,Object> run() {
        List<Map<String,Object>> jobs=jdbc.queryForList("SELECT id,title,description,location,salary_text,experience_text FROM jobs WHERE match_score IS NULL OR recommendation='DISCOVERED'");
        int processed=0, shortlisted=0;
        for (Map<String,Object> job:jobs) {
            String text=(Objects.toString(job.get("title"),"")+" "+Objects.toString(job.get("description"),"")).toLowerCase(Locale.ROOT);
            long hits=SKILLS.stream().filter(s -> text.contains(s)).count();
            int skill=(int)Math.round((hits/(double)SKILLS.size())*35);
            int experience=experienceScore(Objects.toString(job.get("experience_text"),"")+" "+text);
            int salary=salaryScore(Objects.toString(job.get("salary_text"),""));
            int location=locationScore(Objects.toString(job.get("location"),""));
            int role=roleScore(Objects.toString(job.get("title"),""));
            int total=Math.min(100,skill+experience+salary+location+role);
            String rec=total>=80?"SHORTLISTED":total>=65?"REVIEW":"LOW_MATCH";
            String breakdown=String.format(Locale.ROOT,"{\"skills\":%d,\"experience\":%d,\"salary\":%d,\"location\":%d,\"role\":%d}",skill,experience,salary,location,role);
            jdbc.update("UPDATE jobs SET match_score=?,match_breakdown=?::jsonb,recommendation=?,updated_at=now() WHERE id=?",total,breakdown,rec,job.get("id"));
            processed++; if ("SHORTLISTED".equals(rec)) shortlisted++;
        }
        return Map.of("processed",processed,"shortlisted",shortlisted,"message","Rule-based baseline score. Review each job description; undisclosed salary is neutral, not assumed to meet target.");
    }
    private int experienceScore(String s) {
        var m=Pattern.compile("(\\d+)\\s*\\+?\\s*(?:years|yrs)").matcher(s.toLowerCase());
        if (!m.find()) return 12;
        int y=Integer.parseInt(m.group(1)); return y<=4?20:y<=5?15:y<=7?8:2;
    }
    private int salaryScore(String s) {
        if (s==null || s.isBlank()) return 8;
        String x=s.toLowerCase().replace(",","");
        var m=Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(?:-|to)\\s*(\\d+(?:\\.\\d+)?)").matcher(x);
        if (m.find()) { double lo=Double.parseDouble(m.group(1)), hi=Double.parseDouble(m.group(2)); return hi>=12 && lo<=18?15:hi>=10?8:2; }
        return x.contains("lpa")?8:8;
    }
    private int locationScore(String s) { String x=s.toLowerCase(); return x.isBlank()?8:(x.contains("india")||x.contains("remote")||x.contains("bengaluru")||x.contains("bangalore")||x.contains("chandigarh")||x.contains("himachal")?15:7); }
    private int roleScore(String s) { String x=s.toLowerCase(); return (x.contains("java")||x.contains("backend")||x.contains("back-end")||x.contains("spring")||x.contains("microservice"))?15:4; }
}
