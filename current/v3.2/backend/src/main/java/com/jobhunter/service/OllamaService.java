package com.jobhunter.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.*;

@Service
public class OllamaService {
    private final RestClient http;
    private final JdbcTemplate jdbc;
    @Value("${app.ollama-url:http://localhost:11434}") private String ollamaUrl;
    @Value("${app.ollama-model:qwen2.5:3b}") private String model;
    public OllamaService(RestClient http, JdbcTemplate jdbc) { this.http=http; this.jdbc=jdbc; }

    public Map<String,Object> explain(UUID jobId) {
        Map<String,Object> job=jdbc.queryForMap("SELECT title,company,location,description,salary_text,experience_text,match_score,match_breakdown FROM jobs WHERE id=?",jobId);
        Map<String,Object> profile = jdbc.queryForMap("SELECT current_title,experience_years,expected_ctc_min_lpa,expected_ctc_max_lpa,notice_period_days,preferred_locations FROM candidate_profile ORDER BY id LIMIT 1");
        String resume = jdbc.query("SELECT content_text FROM resume_versions WHERE is_master=true ORDER BY updated_at DESC LIMIT 1",
            rs -> rs.next() ? String.valueOf(rs.getString(1)) : "");
        if (resume.length() > 12000) resume = resume.substring(0,12000);
        String prompt = "You are a concise technical recruiter. Evaluate this job using the candidate's profile and uploaded master resume. " +
            "Do not assume the candidate is a Java developer. Do not invent facts. Identify missing information and risks. " +
            "Return sections: fit, matching skills, gaps, experience fit, questions to verify.\\nPROFILE: " + profile +
            "\\nMASTER RESUME: " + resume + "\\nJOB: " + job;
        Map<?,?> response=http.post().uri(ollamaUrl + "/api/generate").body(Map.of("model",model,"prompt",prompt,"stream",false)).retrieve().body(Map.class);
        Object generated = response == null ? "No model response" : response.get("response");
        return Map.of("model",model,"assessment",String.valueOf(generated == null ? "No generated text" : generated),"job",job);
    }

    public Map<String,Object> chat(java.util.List<Map<String,String>> messages) {
        StringBuilder history = new StringBuilder();
        int start = Math.max(0, messages.size() - 12);
        for (int i = start; i < messages.size(); i++) {
            Map<String,String> item = messages.get(i);
            String role = "assistant".equalsIgnoreCase(item.get("role")) ? "Assistant" : "User";
            String content = item.getOrDefault("content", "");
            if (content.length() > 6000) content = content.substring(0, 6000);
            history.append(role).append(": ").append(content).append("\n\n");
        }
        Map<String,Object> profile = jdbc.queryForMap(
            "SELECT current_title,experience_years,expected_ctc_min_lpa,expected_ctc_max_lpa,notice_period_days,preferred_locations FROM candidate_profile ORDER BY id LIMIT 1");
        String resume = jdbc.query("SELECT content_text FROM resume_versions WHERE is_master=true ORDER BY updated_at DESC LIMIT 1",
            rs -> rs.next() ? Objects.toString(rs.getString(1),"") : "");
        if (resume.length() > 6000) resume = resume.substring(0,6000);
        List<Map<String,Object>> facts = jdbc.queryForList(
            "SELECT display_label,data_value FROM candidate_master_data WHERE verified=true ORDER BY display_label");
        String system = "You are JOBHUNTER AI, a practical career and job-search assistant. " +
            "Use the current candidate profile, verified master data and uploaded resume when relevant. " +
            "Do not assume the candidate is a Java developer; recommend roles based on their resume and the user's current request. " +
            "Never invent achievements, employers, certifications, salary facts, application outcomes or personal details. " +
            "If information is missing, ask. Do not recommend bypassing CAPTCHA, access controls, platform restrictions or submitting false information. " +
            "\nCANDIDATE PROFILE: " + profile + "\nVERIFIED MASTER DATA: " + facts +
            "\nMASTER RESUME EXTRACT: " + resume + "\\n";
        Map<?,?> response = http.post().uri(ollamaUrl + "/api/generate")
            .body(Map.of("model", model, "prompt", system + "\nConversation:\n" + history + "Assistant:", "stream", false))
            .retrieve().body(Map.class);
        Object generated = response == null ? null : response.get("response");
        return Map.of("model", model, "reply", String.valueOf(generated == null ?
            "The local AI model returned no response. Check Ollama and the model download." : generated));
    }
}
