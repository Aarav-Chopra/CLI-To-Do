package taskmanager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Task {
    private int id;
    private String title;
    private String priority;   // "high", "medium", "low"
    private String status;     // "pending", "done"
    private String deadline;   // e.g. "2025-06-10", optional
    private String createdAt;

    // Primary constructor for creating a new Task
    public Task(int id, String title, String priority, String deadline) {
        this.id = id;
        this.title = title;
        this.priority = priority.toLowerCase();
        this.status = "pending";
        this.deadline = deadline;
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // Constructor for deserialization or custom instances
    public Task(int id, String title, String priority, String status, String deadline, String createdAt) {
        this.id = id;
        this.title = title;
        this.priority = priority.toLowerCase();
        this.status = status;
        this.deadline = deadline;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority.toLowerCase();
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                ", deadline='" + (deadline != null ? deadline : "None") + '\'' +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}
