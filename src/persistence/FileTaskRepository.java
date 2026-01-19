package persistence;

import model.Task;
import model.PersonalTask;
import model.WorkTask;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FileTaskRepository implements TaskRepository {

    private final String filename;

    public FileTaskRepository(String filename) {
        this.filename = filename;
        try { new File(filename).createNewFile(); } catch (IOException e) { e.printStackTrace(); }
    }

    @Override
    public List<Task> loadAll() {
        List<Task> tasks = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 5); // last field = completed
                String type = parts[0];
                String title = parts[1];
                String desc = parts[2];
                LocalDate dueDate = parts[3].isEmpty() ? null : LocalDate.parse(parts[3]);
                boolean completed = parts.length == 5 && Boolean.parseBoolean(parts[4]);

                Task task;
                if (type.equals("Personal")) task = new model.PersonalTask(title, desc, dueDate);
                else task = new model.WorkTask(title, desc, dueDate);

                task.setCompleted(completed);
                tasks.add(task);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return tasks;
    }

    @Override
    public void addTask(Task task) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename, true))) {
            writer.write(task.getType() + "," + task.getTitle() + "," + task.getDescription() + "," +
                    (task.getDueDate() != null ? task.getDueDate() : ""));
            writer.newLine();
        }
    }

    public void saveAll(List<Task> tasks) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Task task : tasks) {
                writer.write(task.getType() + "," + task.getTitle() + "," +
                        task.getDescription() + "," +
                        (task.getDueDate() != null ? task.getDueDate() : "") + "," +
                        task.isCompleted()); // save completion
                writer.newLine();
            }
        }
    }


}
