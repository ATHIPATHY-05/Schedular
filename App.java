package com.astronaut.scheduler;

import java.util.List;
import java.util.Scanner;

public class App {
    private final TaskManager manager = new TaskManager();
    private final Scanner scanner = new Scanner(System.in);

    public void start() {
        System.out.println("=== Astronaut Daily Schedule Organizer (Student Version) ===");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addTaskFlow();
                    case "2" -> removeTaskFlow();
                    case "3" -> viewAllTasksFlow();
                    case "4" -> editTaskFlow();
                    case "5" -> markCompletedFlow();
                    case "6" -> viewByPriorityFlow();
                    case "0" -> running = false;
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (AppException ex) {
                System.out.println("Error: " + ex.getMessage());
            } catch (Exception ex) {
                System.out.println("Unexpected error: " + ex.getMessage());
            }
        }

        System.out.println("Exiting application. Goodbye!");
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\nMenu:");
        System.out.println("1. Add Task");
        System.out.println("2. Remove Task");
        System.out.println("3. View All Tasks");
        System.out.println("4. Edit Task");
        System.out.println("5. Mark Task Completed");
        System.out.println("6. View Tasks by Priority");
        System.out.println("0. Exit");
        System.out.print("Enter choice: ");
    }

    private void addTaskFlow() {
        System.out.print("Description: ");
        String desc = scanner.nextLine().trim();
        System.out.print("Start Time (HH:mm): ");
        String start = scanner.nextLine().trim();
        System.out.print("End Time (HH:mm): ");
        String end = scanner.nextLine().trim();
        System.out.print("Priority (HIGH / MEDIUM / LOW): ");
        String p = scanner.nextLine().trim().toUpperCase();

        Priority priority;
        try {
            priority = Priority.valueOf(p);
        } catch (Exception e) {
            throw new AppException("Priority must be HIGH, MEDIUM or LOW.");
        }

        manager.addTask(desc, start, end, priority);
        System.out.println("Task added successfully.");
    }

    private void removeTaskFlow() {
        System.out.print("Enter task description to remove: ");
        String desc = scanner.nextLine().trim();
        manager.removeTask(desc);
        System.out.println("Task removed successfully.");
    }

    private void viewAllTasksFlow() {
        List<Task> tasks = manager.getAllTasks();
        if (tasks.isEmpty()) {
            System.out.println("No tasks scheduled for the day.");
            return;
        }
        System.out.println("Tasks:");
        tasks.forEach(t -> System.out.println("  " + t));
    }

    private void editTaskFlow() {
        System.out.print("Enter existing task description to edit: ");
        String oldDesc = scanner.nextLine().trim();

        System.out.println("Leave a field blank to keep current value.");
        System.out.print("New Description: ");
        String newDesc = scanner.nextLine().trim();
        System.out.print("New Start Time (HH:mm): ");
        String newStart = scanner.nextLine().trim();
        System.out.print("New End Time (HH:mm): ");
        String newEnd = scanner.nextLine().trim();
        System.out.print("New Priority (HIGH / MEDIUM / LOW): ");
        String newP = scanner.nextLine().trim().toUpperCase();

        Priority newPriority = null;
        if (!newP.isBlank()) {
            try {
                newPriority = Priority.valueOf(newP);
            } catch (Exception e) {
                throw new AppException("Priority must be HIGH, MEDIUM or LOW.");
            }
        }

        manager.editTask(oldDesc,
                         newDesc.isBlank() ? null : newDesc,
                         newStart.isBlank() ? null : newStart,
                         newEnd.isBlank() ? null : newEnd,
                         newPriority);
        System.out.println("Task updated successfully.");
    }

    private void markCompletedFlow() {
        System.out.print("Enter task description to mark completed: ");
        String desc = scanner.nextLine().trim();
        manager.markTaskCompleted(desc);
        System.out.println("Task marked as completed.");
    }

    private void viewByPriorityFlow() {
        System.out.print("Enter priority (HIGH / MEDIUM / LOW): ");
        String p = scanner.nextLine().trim().toUpperCase();
        Priority priority;
        try {
            priority = Priority.valueOf(p);
        } catch (Exception e) {
            throw new AppException("Priority must be HIGH, MEDIUM or LOW.");
        }
        List<Task> tasks = manager.getTasksByPriority(priority);
        if (tasks.isEmpty()) System.out.println("No tasks with priority " + priority);
        else tasks.forEach(t -> System.out.println("  " + t));
    }
}
