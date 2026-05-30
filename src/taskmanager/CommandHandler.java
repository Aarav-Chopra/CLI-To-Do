package taskmanager;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CommandHandler {
    private final TaskManager taskManager;
    private final StorageManager storageManager;

    public CommandHandler(TaskManager taskManager, StorageManager storageManager) {
        this.taskManager = taskManager;
        this.storageManager = storageManager;
    }

    public boolean handleCommand(String input) {
        List<String> tokens = parseArguments(input);
        if (tokens.isEmpty()) {
            return true;
        }

        String command = tokens.get(0).toLowerCase();

        switch (command) {
            case "add":
                handleExitOrAdd(tokens);
                break;

            case "list":
                handleList(tokens);
                break;

            case "done":
                handleDone(tokens);
                break;

            case "delete":
                handleDelete(tokens);
                break;

            case "search":
                handleSearch(tokens);
                break;

            case "help":
                printHelp();
                break;

            case "exit":
                System.out.println("Saving tasks and exiting. Goodbye!");
                storageManager.saveTasks(taskManager.getAllTasks());
                return false;

            default:
                System.out.println("Unknown command: '" + command + "'. Type 'help' for available commands.");
        }

        return true;
    }

    private void handleExitOrAdd(List<String> tokens) {
        if (tokens.size() < 3) {
            System.out.println("Error: Invalid arguments for add. Usage: add \"title\" priority [deadline]");
            return;
        }
        String title = tokens.get(1);
        String priority = tokens.get(2);
        String deadline = (tokens.size() >= 4) ? tokens.get(3) : null;
        
        try {
            taskManager.addTask(title, priority, deadline);
            storageManager.saveTasks(taskManager.getAllTasks());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleList(List<String> tokens) {
        List<Task> tasks;
        if (tokens.size() > 1) {
            String priority = tokens.get(1);
            tasks = taskManager.filterByPriority(priority);
            System.out.println("--- Tasks Filtered by Priority: " + priority + " ---");
        } else {
            tasks = taskManager.getAllTasks();
            System.out.println("--- All Tasks ---");
        }

        printTaskList(tasks);
    }

    private void handleDone(List<String> tokens) {
        if (tokens.size() < 2) {
            System.out.println("Error: Please specify task ID. Usage: done <id>");
            return;
        }
        try {
            int id = Integer.parseInt(tokens.get(1));
            if (taskManager.completeTask(id)) {
                storageManager.saveTasks(taskManager.getAllTasks());
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Task ID must be a number.");
        }
    }

    private void handleDelete(List<String> tokens) {
        if (tokens.size() < 2) {
            System.out.println("Error: Please specify task ID. Usage: delete <id>");
            return;
        }
        try {
            int id = Integer.parseInt(tokens.get(1));
            if (taskManager.deleteTask(id)) {
                storageManager.saveTasks(taskManager.getAllTasks());
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Task ID must be a number.");
        }
    }

    private void handleSearch(List<String> tokens) {
        if (tokens.size() < 2) {
            System.out.println("Error: Please specify keyword. Usage: search <keyword>");
            return;
        }
        String keyword = tokens.get(1);
        List<Task> results = taskManager.searchByKeyword(keyword);
        System.out.println("--- Search Results for: '" + keyword + "' ---");
        printTaskList(results);
    }

    private void printTaskList(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks to display.");
            return;
        }

        // Create a copy of the list to avoid side effects on the original manager state
        List<Task> sortedTasks = new ArrayList<>(tasks);
        sortedTasks.sort((t1, t2) -> {
            // Sort by:
            // 1. Status (pending tasks first)
            int s1 = t1.getStatus().equals("pending") ? 0 : 1;
            int s2 = t2.getStatus().equals("pending") ? 0 : 1;
            int statusCompare = Integer.compare(s1, s2);
            if (statusCompare != 0) {
                return statusCompare;
            }

            // 2. Priority (high -> medium -> low)
            int p1 = getPriorityValue(t1.getPriority());
            int p2 = getPriorityValue(t2.getPriority());
            if (p1 != p2) {
                return Integer.compare(p1, p2);
            }

            // 3. Deadline (earliest first, nulls last)
            String d1 = t1.getDeadline();
            String d2 = t2.getDeadline();
            if (d1 == null && d2 == null) {
                return Integer.compare(t1.getId(), t2.getId());
            }
            if (d1 == null) return 1;
            if (d2 == null) return -1;
            int deadlineCompare = d1.compareTo(d2);
            if (deadlineCompare != 0) {
                return deadlineCompare;
            }

            // 4. Fallback to ID
            return Integer.compare(t1.getId(), t2.getId());
        });

        System.out.println(String.format("%-4s %-22s %-10s %-8s %-12s", "ID", "TITLE", "PRIORITY", "STATUS", "DEADLINE"));
        System.out.println(String.format("%-4s %-22s %-10s %-8s %-12s", "--", "-----", "--------", "------", "--------"));

        for (Task task : sortedTasks) {
            String title = task.getTitle();
            if (title.length() > 22) {
                title = title.substring(0, 19) + "...";
            }
            String deadline = task.getDeadline();
            if (deadline == null) {
                deadline = "None";
            }
            System.out.println(String.format("%-4d %-22s %-10s %-8s %-12s", 
                task.getId(), 
                title, 
                task.getPriority(), 
                task.getStatus(), 
                deadline));
        }
    }

    private int getPriorityValue(String priority) {
        switch (priority.toLowerCase()) {
            case "high": return 1;
            case "medium": return 2;
            case "low": return 3;
            default: return 4;
        }
    }

    private void printHelp() {
        System.out.println("\nAvailable Commands:");
        System.out.println("  add \"title\" priority [deadline]  - Add a new task (priority: high/medium/low; deadline: optional)");
        System.out.println("  list                             - List all tasks");
        System.out.println("  list <priority>                  - List tasks filtered by priority");
        System.out.println("  done <id>                        - Mark a task as done");
        System.out.println("  delete <id>                      - Delete a task");
        System.out.println("  search <keyword>                 - Search tasks by keyword in title");
        System.out.println("  help                             - Show this help menu");
        System.out.println("  exit                             - Save and exit the application");
    }

    private List<String> parseArguments(String input) {
        List<String> tokens = new ArrayList<>();
        Pattern pattern = Pattern.compile("[^\\s\"']+|\"([^\"]*)\"|'([^']*)'");
        Matcher matcher = pattern.matcher(input);
        while (matcher.find()) {
            if (matcher.group(1) != null) {
                tokens.add(matcher.group(1));
            } else if (matcher.group(2) != null) {
                tokens.add(matcher.group(2));
            } else {
                tokens.add(matcher.group());
            }
        }
        return tokens;
    }
}
