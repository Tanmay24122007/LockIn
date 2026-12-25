package com.example.productivity_app;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/study-logs")
@CrossOrigin(origins = "*")
public class StudyLogController {

    private final StudyLogRepository repository;

    public StudyLogController(StudyLogRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public StudyLog addLog(@RequestBody StudyLog log, HttpSession session) {
        String username = (String) session.getAttribute("username");
        log.setUsername(username);
        if (log.getStudyDate() == null) {
            log.setStudyDate(LocalDate.now());
        }
        return repository.save(log);
    }

    @GetMapping
    public List<StudyLog> getLogsByDate(@RequestParam(required = false) String date, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return List.of();
        LocalDate targetDate = (date != null && !date.isEmpty()) ? LocalDate.parse(date) : LocalDate.now();
        return repository.findByUsernameAndStudyDate(username, targetDate);
    }

    @GetMapping("/summary")
    public Map<String, Integer> getSummary(@RequestParam(required = false) String date, HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return Map.of();
        LocalDate targetDate = (date != null && !date.isEmpty()) ? LocalDate.parse(date) : LocalDate.now();
        List<StudyLog> logs = repository.findByUsernameAndStudyDate(username, targetDate);

        Map<String, Integer> summary = new HashMap<>();
        for (StudyLog log : logs) {
            summary.put(log.getSubject(), summary.getOrDefault(log.getSubject(), 0) + log.getMinutes());
        }
        return summary;
    }

    @DeleteMapping("/{id}")
    public void deleteLog(@PathVariable Long id) {
        repository.deleteById(id);
    }
}
