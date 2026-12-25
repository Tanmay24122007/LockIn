package com.example.productivity_app;

import jakarta.persistence.*;

@Entity
public class TimetableSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String dayOfWeek; // Monday, Tuesday, etc.
    private String timeSlot;  // e.g., 09:00 - 10:00
    private String subject;   // e.g., DSA Lab / Java Study

    public TimetableSlot() {}

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
}
