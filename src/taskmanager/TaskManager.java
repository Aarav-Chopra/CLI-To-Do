package taskmanager;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TaskManager {
    private List<Task> tasks;
    private int nextId;

    public TaskManager() {
        this.tasks = new ArrayList<>();
        this.nextId = 1;
    }

    public void addTask(String title, String priority, String deadline) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be empty.");
        }

        String cleanPriority = priority.trim().toLowerCase();
        if (!cleanPriority.equals("high") && !cleanPriority.equals("medium") && !cleanPriority.equals("low")) {
            throw new IllegalArgumentException("Task priority must be 'high', 'medium', or 'low'.");
        }

        String finalDeadline = null;
        if (deadline != null && !deadline.trim().isEmpty() && !deadline.equalsIgnoreCase("none")) {
            String trimmedDeadline = deadline.trim();
            try {
                java.time.LocalDate.parse(trimmedDeadline, java.time.format.DateTimeFormatter.ISO_LOCAL_DATE);
                finalDeadline = trimmedDeadline;
            } catch (java.time.format.DateTimeParseException e) {
                throw new IllegalArgumentException("Deadline must be in 'yyyy-MM-dd' format (e.g., '2026-06-10').");
            }
        }

        Task task = new Task(nextId++, title.trim(), cleanPriority, finalDeadline);
        tasks.add(task);
        System.out.println("Success: Task added successfully with ID: " + task.getId());
    }

    public boolean deleteTask(int id) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == id) {
                tasks.remove(i);
                System.out.println("Success: Task #" + id + " deleted.");
                return true;
            }
        }
        System.out.println("Error: Task #" + id + " not found.");
        return false;
    }

    public boolean completeTask(int id) {
        for (Task task : tasks) {
            if (task.getId() == id) {
                task.setStatus("done");
                System.out.println("Success: Task #" + id + " marked as done.");
                return true;
            }
        }
        System.out.println("Error: Task #" + id + " not found.");
        return false;
    }

    public List<Task> getAllTasks() {
        return tasks;
    }

    // Set tasks (helpful when loading tasks from storage later)
    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
        // Update nextId for subsequent additions
        this.nextId = tasks.stream()
                .mapToInt(Task::getId)
                .max()
                .orElse(0) + 1;
    }

    public List<Task> filterByPriority(String priority) {
        String query = priority.toLowerCase();
        return tasks.stream()
                .filter(t -> t.getPriority().equals(query))
                .collect(Collectors.toList());
    }

    public List<Task> searchByKeyword(String keyword) {
        String query = keyword.toLowerCase();
        return tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }
}
