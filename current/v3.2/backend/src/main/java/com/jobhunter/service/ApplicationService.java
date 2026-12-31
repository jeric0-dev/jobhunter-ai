package com.jobhunter.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ApplicationService {
    private final JdbcTemplate jdbc;
    private static final Set<String> ALLOWED=Set.of("READY_TO_APPLY","APPLYING","PENDING_ANSWERS","PENDING_REVIEW","SUBMITTED","APPLIED","FAILED","INTERVIEW","REJECTED","OFFER","WITHDRAWN");
    public ApplicationService(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    public Map<String,Object> prepare(UUID jobId) {
        jdbc.update("""
            INSERT INTO applications(job_id,status,resume_version_id)
            VALUES (?, 'READY_TO_APPLY',
                (SELECT id FROM resume_versions WHERE is_master=true ORDER BY updated_at DESC LIMIT 1))
            ON CONFLICT(job_id) DO NOTHING
            """,jobId);
        return jdbc.queryForMap("SELECT a.*,j.title,j.company,j.url FROM applications a JOIN jobs j ON j.id=a.job_id WHERE a.job_id=?",jobId);
    }
    public List<Map<String,Object>> list() { return jdbc.queryForList("SELECT a.*,j.title,j.company,j.url,j.match_score FROM applications a JOIN jobs j ON j.id=a.job_id ORDER BY a.updated_at DESC"); }
    public Map<String,Object> update(UUID id,String status,String notes) {
        String s=status.toUpperCase(); if (!ALLOWED.contains(s)) throw new IllegalArgumentException("Unsupported application status: "+s);
        jdbc.update("UPDATE applications SET status=?,notes=COALESCE(?,notes),applied_at=CASE WHEN ?='APPLIED' AND applied_at IS NULL THEN now() ELSE applied_at END,updated_at=now() WHERE id=?",s,notes,s,id);
        return jdbc.queryForMap("SELECT * FROM applications WHERE id=?",id);
    }
}
