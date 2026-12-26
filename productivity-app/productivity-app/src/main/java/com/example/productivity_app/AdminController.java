package com.example.productivity_app;

import java.util.List;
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

    @GetMapping("/api/admin/users")
    public List<String> getAllUsers(@RequestParam String secret) {
        if (!"YOUR_SECRET_PASSWORD".equals(secret)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }
        return userRepository.findAll()
                .stream()
                .map(User::getUsername)
                .toList();
    }
}
