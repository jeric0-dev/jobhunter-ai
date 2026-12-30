package com.jobhunter.controller;

import com.jobhunter.dto.JobImportRequest;
import com.jobhunter.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:3000")
public class ApiController {
    private final JdbcTemplate jdbc; private final JobService jobs; private final MatchingService matching; private final ApplicationService applications; private final OllamaService ollama;
    public ApiController(JdbcTemplate jdbc,JobService jobs,MatchingService matching,ApplicationService applications,OllamaService ollama) { this.jdbc=jdbc;this.jobs=jobs;this.matching=matching;this.applications=applications;this.ollama=ollama; }
    @GetMapping("/health") public Map<String,Object> health() { return Map.of("status","UP","service","jobhunter-api"); }
    @GetMapping("/profile") public Map<String,Object> profile() {
        Map<String,Object> p=jdbc.queryForMap("SELECT * FROM candidate_profile ORDER BY id LIMIT 1");
        p.put("skills",jdbc.queryForList("SELECT skill FROM candidate_skills WHERE profile_id=? ORDER BY skill",p.get("id")).stream().map(x->x.get("skill")).toList()); return p;
    }
    @PutMapping("/profile") public Map<String,Object> updateProfile(@RequestBody Map<String,Object> r) {
        jdbc.update("UPDATE candidate_profile SET full_name=?,email=?,phone=?,current_title=?,experience_years=?,expected_ctc_min_lpa=?,expected_ctc_max_lpa=?,notice_period_days=?,preferred_locations=?,preferred_work_modes=?,preferred_company_types=?,updated_at=now() WHERE id=(SELECT id FROM candidate_profile ORDER BY id LIMIT 1)",r.get("fullName"),r.get("email"),r.get("phone"),r.getOrDefault("currentTitle","Java Backend Developer"),r.getOrDefault("experienceYears",3),r.getOrDefault("expectedCtcMinLpa",12),r.getOrDefault("expectedCtcMaxLpa",18),r.getOrDefault("noticePeriodDays",60),r.getOrDefault("preferredLocations","India"),r.getOrDefault("preferredWorkModes","REMOTE,HYBRID,ONSITE"),r.getOrDefault("preferredCompanyTypes","PRODUCT"));
        return profile();
    }
    @GetMapping("/jobs") public List<Map<String,Object>> listJobs(@RequestParam(required=false) String recommendation) { return jobs.list(recommendation); }
    @PostMapping("/jobs/import") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> importJob(@Valid @RequestBody JobImportRequest r) { return jobs.importJob(r); }
    @PostMapping("/jobs/discover") public Map<String,Object> discover() { return jobs.discover(); }
    @PostMapping("/matching/run") public Map<String,Object> match() { return matching.run(); }
    @PostMapping("/jobs/{jobId}/explain") public Map<String,Object> explain(@PathVariable UUID jobId) { try{return ollama.explain(jobId);}catch(Exception e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Ollama is unavailable or the model is not downloaded",e);} }
    @PostMapping("/applications/{jobId}/prepare") public Map<String,Object> prepare(@PathVariable UUID jobId) { try{return applications.prepare(jobId);}catch(Exception e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Job not found",e);} }
    @GetMapping("/applications") public List<Map<String,Object>> apps() { return applications.list(); }
    @PatchMapping("/applications/{id}/status") public Map<String,Object> update(@PathVariable UUID id,@RequestBody Map<String,String> r) { try{return applications.update(id,r.getOrDefault("status","READY_TO_APPLY"),r.get("notes"));}catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,e.getMessage());} }
    @GetMapping("/reports/daily") public Map<String,Object> report() {
        Integer discovered=jdbc.queryForObject("SELECT count(*) FROM jobs WHERE discovered_at::date=current_date",Integer.class);
        Integer shortlisted=jdbc.queryForObject("SELECT count(*) FROM jobs WHERE recommendation='SHORTLISTED'",Integer.class);
        Integer applied=jdbc.queryForObject("SELECT count(*) FROM applications WHERE status='APPLIED'",Integer.class);
        return Map.of("date",java.time.LocalDate.now().toString(),"discoveredToday",discovered,"shortlistedTotal",shortlisted,"appliedTotal",applied);
    }
}
