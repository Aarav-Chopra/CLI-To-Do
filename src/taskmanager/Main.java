package taskmanager;

import java.util.Scanner;

public class Main {
    private static final String TASKS_FILE = "tasks.json";

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("        Smart CLI Task Manager");
        System.out.println("==========================================");
        System.out.println("Loading tasks...");

        StorageManager storage = new StorageManager(TASKS_FILE);
        TaskManager manager = new TaskManager();
        
        // Load tasks from storage
        manager.setTasks(storage.loadTasks());
        System.out.println("Loaded " + manager.getAllTasks().size() + " tasks from " + TASKS_FILE);
        System.out.println("Type 'help' to see list of commands, or 'exit' to quit.\n");

        CommandHandler handler = new CommandHandler(manager, storage);
        Scanner scanner = new Scanner(System.in);

        boolean running = true;
        while (running) {
            System.out.print("taskmanager> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            running = handler.handleCommand(line);
        }

        scanner.close();
    }
}
