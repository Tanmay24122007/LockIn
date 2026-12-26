package com.example.productivity_app;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepository;

    public AuthController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/guest")
public Map<String, Object> guestLogin(HttpSession session) {
    String guestName = "guest_" + (1000 + new java.util.Random().nextInt(9000));
    while (userRepository.findByUsername(guestName).isPresent()) {
        guestName = "guest_" + (1000 + new java.util.Random().nextInt(9000));
    }
    userRepository.save(new User(guestName, hashPassword("guest_temp_pass")));
    session.setAttribute("username", guestName);
    return Map.of("success", true, "username", guestName);
}



    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> body, HttpSession session) {
        String username = body.get("username").trim().toLowerCase();
        String password = body.get("password");

        if (username.isEmpty() || password.length() < 4) {
            return Map.of("success", false, "message", "Username required and password must be at least 4 characters.");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            return Map.of("success", false, "message", "Username already taken.");
        }

        userRepository.save(new User(username, hashPassword(password)));
        session.setAttribute("username", username);
        return Map.of("success", true, "username", username);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body, HttpSession session) {
        String username = body.get("username").trim().toLowerCase();
        String password = body.get("password");

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty() || !userOpt.get().getPasswordHash().equals(hashPassword(password))) {
            return Map.of("success", false, "message", "Invalid username or password.");
        }

        session.setAttribute("username", username);
        return Map.of("success", true, "username", username);
    }

    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        return Map.of("success", true);
    }

    @GetMapping("/me")
    public Map<String, Object> currentUser(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) {
            return Map.of("loggedIn", false);
        }
        return Map.of("loggedIn", true, "username", username);
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
