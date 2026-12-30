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
        String system = """
            You are JOBHUNTER AI, a practical career and job-search assistant.
            The candidate is a Java Backend Developer with 3+ years of experience.
            Known skills: Java, Spring Boot, Microservices, REST APIs, Apache Kafka,
            PostgreSQL, MySQL, Maven, Docker, Kubernetes and AWS fundamentals.
            Target compensation: INR 12-18 LPA. Notice period: 60 days.
            Preferred market: India; product companies; remote, hybrid or onsite.
            Give accurate, actionable answers with concise steps and examples.
            Never invent candidate achievements, employers, certifications, salary facts,
            application outcomes or personal details. If information is missing, ask.
            For job applications, do not recommend bypassing CAPTCHA, access controls,
            platform restrictions or submitting false information. Clearly distinguish
            general guidance from facts stored in the candidate profile.
            """;
        Map<?,?> response = http.post().uri(ollamaUrl + "/api/generate")
            .body(Map.of("model", model, "prompt", system + "\nConversation:\n" + history + "Assistant:", "stream", false))
            .retrieve().body(Map.class);
        Object generated = response == null ? null : response.get("response");
        return Map.of("model", model, "reply", String.valueOf(generated == null ?
            "The local AI model returned no response. Check Ollama and the model download." : generated));
    }
}
