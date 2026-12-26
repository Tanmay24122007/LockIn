package com.example.productivity_app;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/study-logs")
@CrossOrigin(origins = "*")
public class StudyLogController {

    private final StudyLogRepository repository;

    public StudyLogController(StudyLogRepository repository) {
        this.repository = repository;
    }

       @GetMapping("/streak")
    public Map<String, Object> getStreak(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return Map.of(
                "currentStreak", 0,
                "maxStreak", 0,
                "totalActiveDays", 0,
                "studiedToday", false,
                "dailyMinutes", Map.of()
            );
        }

        List<StudyLog> logs = repository.findByUsername(username);
        Map<LocalDate, Integer> minutesByDate = new HashMap<>();

        for (StudyLog log : logs) {
            if (log.getStudyDate() != null) {
                minutesByDate.merge(log.getStudyDate(), log.getMinutes(), Integer::sum);
            }
        }

        Set<LocalDate> studyDates = minutesByDate.keySet();
        LocalDate today = LocalDate.now();
        boolean studiedToday = studyDates.contains(today);

        // 1. Current Streak
        LocalDate checkDate = studiedToday ? today : today.minusDays(1);
        int currentStreak = 0;
        while (studyDates.contains(checkDate)) {
            currentStreak++;
            checkDate = checkDate.minusDays(1);
        }

        // 2. Max Streak
        List<LocalDate> sortedDates = studyDates.stream().sorted().collect(Collectors.toList());
        int maxStreak = 0;
        int tempStreak = 0;
        LocalDate prev = null;
        for (LocalDate d : sortedDates) {
            if (prev != null && prev.plusDays(1).equals(d)) {
                tempStreak++;
            } else {
                tempStreak = 1;
            }
            maxStreak = Math.max(maxStreak, tempStreak);
            prev = d;
        }

        // 3. Convert LocalDate keys to String ("YYYY-MM-DD") for JSON
        Map<String, Integer> dailyMinutes = new HashMap<>();
        minutesByDate.forEach((date, mins) -> dailyMinutes.put(date.toString(), mins));

        Map<String, Object> response = new HashMap<>();
        response.put("currentStreak", currentStreak);
        response.put("maxStreak", maxStreak);
        response.put("totalActiveDays", studyDates.size());
        response.put("studiedToday", studiedToday);
        response.put("dailyMinutes", dailyMinutes);
        return response;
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
