package com.example.productivity_app;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private StudyLogRepository studyLogRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @GetMapping("/api/admin/users")
    public List<User> getAllUsers(@RequestParam String secret) {
        if (!"YOUR_SECRET_PASSWORD".equals(secret)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        return userRepository.findAll();
    }

    @GetMapping("/api/admin/all")
    public Map<String, Object> getFullDetails(@RequestParam String secret) {
        if (!"YOUR_SECRET_PASSWORD".equals(secret)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("users", userRepository.findAll());
        data.put("tasks", taskRepository.findAll());
        data.put("studyLogs", studyLogRepository.findAll());
        data.put("chatMessages", chatMessageRepository.findAll());
        return data;
    }
}
