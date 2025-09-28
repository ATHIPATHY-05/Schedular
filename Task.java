package com.astronaut.scheduler;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Task implements Comparable<Task> {
    private String description;
    private LocalTime start;
    private LocalTime end;
    private Priority priority;
    private boolean completed;

    private static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm");

    public Task(String description, String startStr, String endStr, Priority priority) {
        if (description == null || description.isBlank()) {
            throw new AppException("Description cannot be empty.");
        }
        try {
            this.start = LocalTime.parse(startStr, TF);
            this.end = LocalTime.parse(endStr, TF);
        } catch (DateTimeParseException e) {
            throw new AppException("Invalid time format. Use HH:mm (e.g., 07:30).");
        }
        if (!end.isAfter(start)) {
            throw new AppException("End time must be after start time.");
        }
        this.description = description;
        this.priority = priority;
        this.completed = false;
    }

    // getters
    public String getDescription() { return description; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public Priority getPriority() { return priority; }
    public boolean isCompleted() { return completed; }

    // mark completed
    public void setCompleted(boolean completed) { this.completed = completed; }

    // atomic update used by TaskManager
    public void update(String newDescription, LocalTime newStart, LocalTime newEnd, Priority newPriority) {
        if (newDescription == null || newDescription.isBlank()) {
            throw new AppException("Description cannot be empty.");
        }
        if (!newEnd.isAfter(newStart)) {
            throw new AppException("End time must be after start time.");
        }
        this.description = newDescription;
        this.start = newStart;
        this.end = newEnd;
        this.priority = newPriority;
    }

    @Override
    public String toString() {
        String done = completed ? "[COMPLETED] " : "";
        return String.format("%s%s - %s: %s [%s]",
                done,
                start.format(TF),
                end.format(TF),
                description,
                priority);
    }

    @Override
    public int compareTo(Task o) {
        int c = this.start.compareTo(o.start);
        return (c != 0) ? c : this.end.compareTo(o.end);
    }
}
