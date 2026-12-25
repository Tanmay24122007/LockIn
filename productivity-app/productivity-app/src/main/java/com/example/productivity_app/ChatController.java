package com.example.productivity_app;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatMessageRepository repository;

    public ChatController(ChatMessageRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<ChatMessage> getMessages() {
        return repository.findTop50ByOrderByIdAsc();
    }

    @PostMapping
    public ChatMessage sendMessage(@RequestBody Map<String, String> body, HttpSession session) {
        String sender = (String) session.getAttribute("username");
        if (sender == null) sender = "Guest";
        String content = body.get("content");
        return repository.save(new ChatMessage(sender, content));
    }
}
