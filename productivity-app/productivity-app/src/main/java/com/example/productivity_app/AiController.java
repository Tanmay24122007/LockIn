package com.example.productivity_app;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai")
@CrossOrigin(origins = "*")
public class AiController {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final TaskRepository taskRepository;
    private final RestClient restClient = RestClient.create();

    public AiController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @PostMapping("/help")
    public Map<String, String> aiHelp(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        String prompt = "You are a concise, friendly B.Tech CSE tutor. "
                + "Clear the student's doubt clearly with short explanations and code examples if needed.\n\n"
                + "Student's Doubt:\n" + question;

        return Map.of("result", callGemini(prompt));
    }

    @PostMapping("/timetable")
    public Map<String, String> generateTimetable(@RequestBody Map<String, String> body, HttpSession session) {
        String hoursPerDay = body.get("hoursPerDay");
        String weakSubjects = body.get("weakSubjects");
        String username = (String) session.getAttribute("username");

        List<Task> userTasks = (username != null)
                ? taskRepository.findByUsername(username)
                : List.of();

        String pendingTasks = userTasks.stream()
                .filter(t -> !t.isCompleted())
                .map(t -> "- [" + t.getType() + "] " + t.getTitle() + " (" + t.getSubject() + "), Due: " + t.getDueDate())
                .collect(Collectors.joining("\n"));

        if (pendingTasks.isEmpty()) {
            pendingTasks = "No urgent assignments or exams currently logged.";
        }

        String prompt = "Create a realistic 7-day study timetable for a 1st-year B.Tech CSE student.\n"
                + "Daily available study time: " + hoursPerDay + " hours\n"
                + "Weak subjects needing extra focus: " + weakSubjects + "\n"
                + "Upcoming deadlines:\n" + pendingTasks + "\n\n"
                + "Format the output cleanly day-by-day (Day 1 to Day 7) with time blocks, subjects, and short breaks.";

        return Map.of("result", callGemini(prompt));
    }

    @SuppressWarnings("rawtypes")
    private String callGemini(String prompt) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return "API Error: GEMINI_API_KEY is empty. Restart VS Code after running setx.";
        }

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent";

        Map<String, Object> requestBody = Map.of(
            "contents", List.of(
                Map.of("parts", List.of(Map.of("text", prompt)))
            )
        );

        try {
            Map response = restClient.post()
                    .uri(url)
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey.trim())
                    .body(requestBody)
                    .retrieve()
                    .body(Map.class);

            List candidates = (List) response.get("candidates");
            Map content = (Map) ((Map) candidates.get(0)).get("content");
            List parts = (List) content.get("parts");
            return (String) ((Map) parts.get(0)).get("text");
        } catch (Exception e) {
            return "API Error: " + e.getMessage();
        }
    }
}
