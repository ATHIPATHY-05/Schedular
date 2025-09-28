package com.astronaut.scheduler;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TaskManager {
    private final List<Task> tasks = new ArrayList<>();
    private static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm");

    // Add using raw strings (App keeps UI; Task handles parsing/validation)
    public synchronized void addTask(String description, String startStr, String endStr, Priority priority) {
        Task newTask = new Task(description, startStr, endStr, priority);
        // check overlap
        for (Task t : tasks) {
            if (overlaps(t, newTask)) {
                throw new AppException("Task conflicts with existing task '" + t.getDescription() + "'.");
            }
        }
        tasks.add(newTask);
        Collections.sort(tasks);
    }

    public synchronized void removeTask(String description) {
        Task found = findByDescription(description);
        tasks.remove(found);
    }

    public synchronized List<Task> getAllTasks() {
        return Collections.unmodifiableList(new ArrayList<>(tasks));
    }

    public synchronized void editTask(String oldDescription,
                                      String newDescriptionOrNull,
                                      String newStartOrNull,
                                      String newEndOrNull,
                                      Priority newPriorityOrNull) {
        Task existing = findByDescription(oldDescription);

        // keep current values if user left the field blank
        String descToSet = (newDescriptionOrNull == null) ? existing.getDescription() : newDescriptionOrNull;
        LocalTime startToSet = existing.getStart();
        LocalTime endToSet = existing.getEnd();
        if (newStartOrNull != null) {
            try {
                startToSet = LocalTime.parse(newStartOrNull, TF);
            } catch (DateTimeParseException e) {
                throw new AppException("Invalid start time format. Use HH:mm.");
            }
        }
        if (newEndOrNull != null) {
            try {
                endToSet = LocalTime.parse(newEndOrNull, TF);
            } catch (DateTimeParseException e) {
                throw new AppException("Invalid end time format. Use HH:mm.");
            }
        }
        Priority pToSet = (newPriorityOrNull == null) ? existing.getPriority() : newPriorityOrNull;

        if (!endToSet.isAfter(startToSet)) {
            throw new AppException("End time must be after start time.");
        }

        // overlap check excluding the task being edited
        for (Task t : tasks) {
            if (t == existing) continue;
            if (startToSet.isBefore(t.getEnd()) && t.getStart().isBefore(endToSet)) {
                throw new AppException("Updated task conflicts with existing task '" + t.getDescription() + "'.");
            }
        }

        // All good -> update the existing object
        existing.update(descToSet, startToSet, endToSet, pToSet);
        Collections.sort(tasks);
    }

    public synchronized void markTaskCompleted(String description) {
        Task t = findByDescription(description);
        t.setCompleted(true);
    }

    public synchronized List<Task> getTasksByPriority(Priority priority) {
        List<Task> out = new ArrayList<>();
        for (Task t : tasks) {
            if (t.getPriority() == priority) out.add(t);
        }
        return out;
    }

    // helper
    private Task findByDescription(String description) {
        return tasks.stream()
                .filter(t -> t.getDescription().equalsIgnoreCase(description))
                .findFirst()
                .orElseThrow(() -> new AppException("Task not found: " + description));
    }

    // intervals [start,end) overlap test:
    private boolean overlaps(Task a, Task b) {
        return a.getStart().isBefore(b.getEnd()) && b.getStart().isBefore(a.getEnd());
    }
}
