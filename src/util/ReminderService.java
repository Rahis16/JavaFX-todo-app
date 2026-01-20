package util;

import javafx.scene.control.Alert;
import model.Task;

import java.time.LocalDate;
import java.util.List;

public class ReminderService {

    public static void checkReminders(List<Task> tasks) {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        for (Task task : tasks) {

            if (task.isCompleted() || task.getDueDate() == null) {
                continue;
            }

            if (task.getDueDate().isEqual(today)) {
                showReminder("Task Due Today", task);
            }
            else if (task.getDueDate().isEqual(tomorrow)) {
                showReminder("Task Due Tomorrow", task);
            }
        }
    }

    private static void showReminder(String title, Task task) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Reminder");
        alert.setHeaderText(title);
        alert.setContentText(
                "Task: " + task.getTitle() +
                        "\nDue Date: " + task.getDueDate()
        );
        alert.show();
    }
}
