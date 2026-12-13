import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Scanner;

/**
 * Task Management Application
 * Allows a user to add, view, complete, remove, and search tasks.
 * Tasks are saved in tasks.txt and loaded when the program starts.
 */
public class Main {
    private static final Path DATA_FILE = Path.of("tasks.txt");
    private static final Scanner INPUT = new Scanner(System.in);
    private static final List<Task> tasks = new ArrayList<>();

    public static void main(String[] args) {
        loadTasks();

        boolean running = true;
        while (running) {
            displayMenu();
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1 -> addTask();
                case 2 -> viewTasks();
                case 3 -> completeTask();
                case 4 -> removeTask();
                case 5 -> searchTasks();
                case 6 -> {
                    saveTasks();
                    System.out.println("Tasks saved. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please choose 1 through 6.");
            }
            System.out.println();
        }
    }

    private static void displayMenu() {
        System.out.println("================================");
        System.out.println("       TASK MANAGEMENT APP      ");
        System.out.println("================================");
        System.out.println("1. Add a task");
        System.out.println("2. View all tasks");
        System.out.println("3. Mark a task as complete");
        System.out.println("4. Remove a task");
        System.out.println("5. Search tasks");
        System.out.println("6. Save and exit");
        System.out.println("--------------------------------");
    }

    private static void addTask() {
        System.out.println("\n--- Add a Task ---");
        String title = readNonEmptyLine("Task title: ");
        System.out.print("Task description: ");
        String description = INPUT.nextLine().trim();

        tasks.add(new Task(title, description));
        saveTasks();
        System.out.println("Task added successfully.");
    }

    private static void viewTasks() {
        System.out.println("\n--- All Tasks ---");
        if (tasks.isEmpty()) {
            System.out.println("There are no tasks yet.");
            return;
        }

        for (int i = 0; i < tasks.size(); i++) {
            printTask(i, tasks.get(i));
        }
    }

    private static void completeTask() {
        System.out.println("\n--- Mark a Task Complete ---");
        if (tasks.isEmpty()) {
            System.out.println("There are no tasks to update.");
            return;
        }

        viewTasks();
        int index = readInt("Enter the task number to mark complete: ") - 1;
        if (!isValidIndex(index)) {
            System.out.println("That task number does not exist.");
            return;
        }

        Task task = tasks.get(index);
        if (task.isComplete()) {
            System.out.println("That task is already complete.");
        } else {
            task.setComplete(true);
            saveTasks();
            System.out.println("Task marked as complete.");
        }
    }

    private static void removeTask() {
        System.out.println("\n--- Remove a Task ---");
        if (tasks.isEmpty()) {
            System.out.println("There are no tasks to remove.");
            return;
        }

        viewTasks();
        int index = readInt("Enter the task number to remove: ") - 1;
        if (!isValidIndex(index)) {
            System.out.println("That task number does not exist.");
            return;
        }

        Task removed = tasks.remove(index);
        saveTasks();
        System.out.println("Removed: " + removed.getTitle());
    }

    private static void searchTasks() {
        System.out.println("\n--- Search Tasks ---");
        if (tasks.isEmpty()) {
            System.out.println("There are no tasks to search.");
            return;
        }

        System.out.print("Enter a word or phrase to search for: ");
        String keyword = INPUT.nextLine().trim().toLowerCase();

        if (keyword.isEmpty()) {
            System.out.println("Please enter a search term.");
            return;
        }

        int matches = 0;
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            if (task.getTitle().toLowerCase().contains(keyword)
                    || task.getDescription().toLowerCase().contains(keyword)) {
                printTask(i, task);
                matches++;
            }
        }

        if (matches == 0) {
            System.out.println("No matching tasks were found.");
        } else {
            System.out.println(matches + " matching task(s) found.");
        }
    }

    private static void printTask(int index, Task task) {
        String status = task.isComplete() ? "Complete" : "Incomplete";
        System.out.println((index + 1) + ". " + task.getTitle());
        System.out.println("   Description: "
                + (task.getDescription().isEmpty() ? "(none)" : task.getDescription()));
        System.out.println("   Status: " + status);
    }

    private static boolean isValidIndex(int index) {
        return index >= 0 && index < tasks.size();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static String readNonEmptyLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = INPUT.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("This field cannot be blank.");
        }
    }

    private static void saveTasks() {
        try (BufferedWriter writer = Files.newBufferedWriter(
                DATA_FILE, StandardCharsets.UTF_8)) {
            for (Task task : tasks) {
                String encodedTitle = encode(task.getTitle());
                String encodedDescription = encode(task.getDescription());
                writer.write(encodedTitle + "\t" + encodedDescription
                        + "\t" + task.isComplete());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save tasks: " + e.getMessage());
        }
    }

    private static void loadTasks() {
        if (!Files.exists(DATA_FILE)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                DATA_FILE, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\t", -1);
                if (parts.length != 3) {
                    continue;
                }

                try {
                    String title = decode(parts[0]);
                    String description = decode(parts[1]);
                    boolean complete = Boolean.parseBoolean(parts[2]);
                    tasks.add(new Task(title, description, complete));
                } catch (IllegalArgumentException e) {
                    System.out.println("Skipped an invalid task record.");
                }
            }
            System.out.println(tasks.size() + " task(s) loaded.");
        } catch (IOException e) {
            System.out.println("Could not load saved tasks: " + e.getMessage());
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(
                value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value),
                StandardCharsets.UTF_8);
    }

    private static class Task {
        private final String title;
        private final String description;
        private boolean complete;

        public Task(String title, String description) {
            this(title, description, false);
        }

        public Task(String title, String description, boolean complete) {
            this.title = title;
            this.description = description;
            this.complete = complete;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public boolean isComplete() {
            return complete;
        }

        public void setComplete(boolean complete) {
            this.complete = complete;
        }
    }
}

