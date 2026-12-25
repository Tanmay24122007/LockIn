package com.example.productivity_app;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TimetableSlotRepository extends JpaRepository<TimetableSlot, Long> {
    List<TimetableSlot> findByUsername(String username);
}
