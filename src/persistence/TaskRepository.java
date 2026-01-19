package persistence;

import model.Task;
import java.util.List;

public interface TaskRepository {
    List<Task> loadAll();          // abstract method to load tasks
    void addTask(Task task) throws Exception;
}
