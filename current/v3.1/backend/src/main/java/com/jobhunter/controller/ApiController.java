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
    @PutMapping("/jobs/{jobId}") public Map<String,Object> editJob(@PathVariable UUID jobId,@RequestBody Map<String,Object> body) { try{return jobs.update(jobId,body);}catch(NoSuchElementException e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,e.getMessage());} }
    @DeleteMapping("/jobs/{jobId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteJob(@PathVariable UUID jobId) { try{jobs.delete(jobId);}catch(NoSuchElementException e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,e.getMessage());} }
    @PostMapping("/jobs/bulk-delete") public Map<String,Object> bulkDelete(@RequestBody Map<String,List<UUID>> body) { return Map.of("deleted",jobs.deleteSelected(body.getOrDefault("ids",List.of()))); }
    @DeleteMapping("/jobs") public Map<String,Object> clearJobs() { return Map.of("deleted",jobs.clearAll()); }
    @PostMapping("/jobs/{jobId}/archive") public Map<String,Object> archiveJob(@PathVariable UUID jobId) { try{return jobs.archive(jobId);}catch(NoSuchElementException e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,e.getMessage());} }
    @PostMapping("/jobs/discover") public Map<String,Object> discover() { return jobs.discover(); }
    @PostMapping("/matching/run") public Map<String,Object> match() { return matching.run(); }
    @PostMapping("/jobs/{jobId}/explain") public Map<String,Object> explain(@PathVariable UUID jobId) { try{return ollama.explain(jobId);}catch(Exception e){throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Ollama is unavailable or the model is not downloaded",e);} }
    @PostMapping("/applications/{jobId}/prepare") public Map<String,Object> prepare(@PathVariable UUID jobId) { try{return applications.prepare(jobId);}catch(Exception e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Job not found",e);} }
    @GetMapping("/applications") public List<Map<String,Object>> apps() { return applications.list(); }
    @PatchMapping("/applications/{id}/status") public Map<String,Object> update(@PathVariable UUID id,@RequestBody Map<String,String> r) { try{return applications.update(id,r.getOrDefault("status","READY_TO_APPLY"),r.get("notes"));}catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,e.getMessage());} }
    @GetMapping("/questions") public List<Map<String,Object>> questions(@RequestParam(required=false) String status) {
        if(status==null||status.isBlank()) return jdbc.queryForList("SELECT q.*,a.job_id,j.title,j.company,j.url FROM application_questions q JOIN applications a ON a.id=q.application_id JOIN jobs j ON j.id=a.job_id WHERE j.deleted_at IS NULL ORDER BY q.created_at DESC");
        return jdbc.queryForList("SELECT q.*,a.job_id,j.title,j.company,j.url FROM application_questions q JOIN applications a ON a.id=q.application_id JOIN jobs j ON j.id=a.job_id WHERE q.status=? AND j.deleted_at IS NULL ORDER BY q.created_at DESC",status.toUpperCase());
    }
    @PostMapping("/applications/{applicationId}/questions") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> addQuestion(@PathVariable UUID applicationId,@RequestBody Map<String,Object> r) {
        UUID id=UUID.randomUUID(); jdbc.update("INSERT INTO application_questions(id,application_id,question_text,question_type,required,suggested_answer) VALUES (?,?,?, ?,?,?)",id,applicationId,r.get("question"),r.getOrDefault("type","TEXT"),r.getOrDefault("required",true),r.get("suggestedAnswer"));
        jdbc.update("UPDATE applications SET status='PENDING_ANSWERS',updated_at=now() WHERE id=?",applicationId);
        jdbc.update("INSERT INTO application_events(application_id,event_type,details) VALUES (?,'QUESTION_ADDED',?)",applicationId,r.get("question"));
        return jdbc.queryForMap("SELECT * FROM application_questions WHERE id=?",id);
    }
    @PutMapping("/questions/{questionId}") public Map<String,Object> answerQuestion(@PathVariable UUID questionId,@RequestBody Map<String,String> r) {
        int n=jdbc.update("UPDATE application_questions SET answer_text=?,status='ANSWERED',updated_at=now() WHERE id=?",r.get("answer"),questionId);
        if(n==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Question not found");
        Map<String,Object> q=jdbc.queryForMap("SELECT * FROM application_questions WHERE id=?",questionId);
        Integer pending=jdbc.queryForObject("SELECT count(*) FROM application_questions WHERE application_id=? AND required=true AND status='PENDING'",Integer.class,q.get("application_id"));
        if(pending==0) jdbc.update("UPDATE applications SET status='PENDING_REVIEW',updated_at=now() WHERE id=? AND status='PENDING_ANSWERS'",q.get("application_id"));
        return q;
    }
    @PostMapping("/questions/{questionId}/review") public Map<String,Object> reviewQuestion(@PathVariable UUID questionId) {
        int n=jdbc.update("UPDATE application_questions SET status='REVIEWED',updated_at=now() WHERE id=? AND status='ANSWERED'",questionId);
        if(n==0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Answer the question before reviewing it");
        return jdbc.queryForMap("SELECT * FROM application_questions WHERE id=?",questionId);
    }
    @GetMapping("/resumes") public List<Map<String,Object>> resumes() { return jdbc.queryForList("SELECT id,name,file_name,is_master,created_at,updated_at,length(content_text) AS content_length FROM resume_versions ORDER BY is_master DESC,updated_at DESC"); }
    @PostMapping("/resumes") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> saveResume(@RequestBody Map<String,Object> r) {
        UUID id=UUID.randomUUID(); boolean master=Boolean.TRUE.equals(r.get("isMaster"));
        if(master) jdbc.update("UPDATE resume_versions SET is_master=false,updated_at=now() WHERE is_master=true");
        jdbc.update("INSERT INTO resume_versions(id,name,file_name,content_text,is_master) VALUES (?,?,?,?,?)",id,r.getOrDefault("name","Resume"),r.get("fileName"),r.getOrDefault("contentText",""),master);
        return jdbc.queryForMap("SELECT id,name,file_name,is_master,created_at,updated_at,length(content_text) AS content_length FROM resume_versions WHERE id=?",id);
    }
    @GetMapping("/resumes/{resumeId}") public Map<String,Object> getResume(@PathVariable UUID resumeId) { try{return jdbc.queryForMap("SELECT * FROM resume_versions WHERE id=?",resumeId);}catch(Exception e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Resume not found");} }
    @PutMapping("/resumes/{resumeId}") public Map<String,Object> updateResume(@PathVariable UUID resumeId,@RequestBody Map<String,Object> r) {
        boolean master=Boolean.TRUE.equals(r.get("isMaster")); if(master) jdbc.update("UPDATE resume_versions SET is_master=false WHERE is_master=true AND id<>?",resumeId);
        int n=jdbc.update("UPDATE resume_versions SET name=COALESCE(?,name),file_name=COALESCE(?,file_name),content_text=COALESCE(?,content_text),is_master=?,updated_at=now() WHERE id=?",r.get("name"),r.get("fileName"),r.get("contentText"),master,resumeId);
        if(n==0) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Resume not found"); return getResume(resumeId);
    }
    @DeleteMapping("/resumes/{resumeId}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deleteResume(@PathVariable UUID resumeId) { jdbc.update("DELETE FROM resume_versions WHERE id=?",resumeId); }
    @GetMapping("/reports/daily") public Map<String,Object> report() {
        Integer discovered=jdbc.queryForObject("SELECT count(*) FROM jobs WHERE discovered_at::date=current_date",Integer.class);
        Integer shortlisted=jdbc.queryForObject("SELECT count(*) FROM jobs WHERE recommendation='SHORTLISTED'",Integer.class);
        Integer applied=jdbc.queryForObject("SELECT count(*) FROM applications WHERE status='APPLIED'",Integer.class);
        return Map.of("date",java.time.LocalDate.now().toString(),"discoveredToday",discovered,"shortlistedTotal",shortlisted,"appliedTotal",applied);
    }

    @PostMapping("/assistant/chat")
    public Map<String,Object> chat(@RequestBody Map<String,List<Map<String,String>>> body) {
        List<Map<String,String>> messages = body.getOrDefault("messages", List.of());
        if (messages.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one message is required");
        try { return ollama.chat(messages); }
        catch (Exception e) { throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
            "Local AI is unavailable. Check that Ollama is running and the configured model is installed.", e); }
    }
}
