package com.example.productivity_app;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface StudyLogRepository extends JpaRepository<StudyLog, Long> {
    List<StudyLog> findByUsername(String username);
    List<StudyLog> findByUsernameAndStudyDate(String username, LocalDate studyDate);
}
