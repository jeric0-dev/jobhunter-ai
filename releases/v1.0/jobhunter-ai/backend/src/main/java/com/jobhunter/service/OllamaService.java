package com.jobhunter.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.Map;
import java.util.UUID;

@Service
public class OllamaService {
    private final RestClient http;
    private final JdbcTemplate jdbc;
    @Value("${app.ollama-url:http://localhost:11434}") private String ollamaUrl;
    @Value("${app.ollama-model:qwen2.5:3b}") private String model;
    public OllamaService(RestClient http, JdbcTemplate jdbc) { this.http=http; this.jdbc=jdbc; }

    public Map<String,Object> explain(UUID jobId) {
        Map<String,Object> job=jdbc.queryForMap("SELECT title,company,location,description,salary_text,experience_text,match_score,match_breakdown FROM jobs WHERE id=?",jobId);
        String prompt = "You are a concise technical recruiter. Evaluate this job for a Java backend developer with 3+ years of experience and skills Java, Spring Boot, Microservices, REST APIs, Kafka, PostgreSQL, MySQL, Maven, Docker, Kubernetes and AWS fundamentals. Target salary is INR 12-18 LPA; notice period is 60 days. Do not invent facts. Explicitly identify missing information and risks. Return a short assessment with sections: fit, strengths, gaps, questions to verify.\nJOB: " + job;
        Map<?,?> response=http.post().uri(ollamaUrl + "/api/generate").body(Map.of("model",model,"prompt",prompt,"stream",false)).retrieve().body(Map.class);
        Object generated = response == null ? "No model response" : response.get("response");
        return Map.of("model",model,"assessment",String.valueOf(generated == null ? "No generated text" : generated),"job",job);
    }
}
