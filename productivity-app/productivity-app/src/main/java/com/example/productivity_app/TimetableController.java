package com.example.productivity_app;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/timetable")
@CrossOrigin(origins = "*")
public class TimetableController {

    private final TimetableSlotRepository repository;

    public TimetableController(TimetableSlotRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<TimetableSlot> getTimetable(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username == null) return List.of();
        return repository.findByUsername(username);
    }

    @PostMapping
    public TimetableSlot addSlot(@RequestBody TimetableSlot slot, HttpSession session) {
        String username = (String) session.getAttribute("username");
        slot.setUsername(username);
        return repository.save(slot);
    }

    @DeleteMapping("/{id}")
    public void deleteSlot(@PathVariable Long id) {
        repository.deleteById(id);
    }
}
