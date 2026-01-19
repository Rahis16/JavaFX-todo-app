package application;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.PersonalTask;
import model.Task;
import model.WorkTask;
import persistence.FileTaskRepository;
import persistence.TaskRepository;

import java.time.LocalDate;
import java.util.List;

public class Main extends Application {

    private TaskRepository repository;
    private ObservableList<Task> taskObservableList;

    @Override
    public void start(Stage stage) {
        // Initialize repository
        repository = new FileTaskRepository("data/tasks.txt");
        taskObservableList = FXCollections.observableArrayList();

        // Load tasks from file
        List<Task> tasks = repository.loadAll();
        taskObservableList.addAll(tasks);

        // --- UI ---
        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        Label titleLabel = new Label("Task Manager - Manage your TODO Lists");
        titleLabel.getStyleClass().add("title");


        TextField titleField = new TextField();
        titleField.setPromptText("Task Title");

        TextArea descField = new TextArea();
        descField.setPromptText("Description");

        DatePicker datePicker = new DatePicker();

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Personal", "Work");
        typeBox.setPromptText("Select Task Type");

        Button addButton = new Button("Add Task");

        ListView<Task> taskListView = new ListView<>(taskObservableList);
        taskListView.setPrefHeight(400);

        // Custom cell for ListView with checkbox + delete
        taskListView.setCellFactory(list -> new ListCell<Task>() {
            private final CheckBox completedCheck = new CheckBox();
            private final Button deleteBtn = new Button("Delete");
            private final HBox hbox = new HBox(10);

            {
                hbox.getChildren().addAll(completedCheck, deleteBtn);

                deleteBtn.setOnAction(e -> {
                    Task task = getItem();
                    if (task != null) {
                        taskObservableList.remove(task);
                        saveAllTasks();
                    }
                });

                completedCheck.setOnAction(e -> {
                    Task task = getItem();
                    if (task != null) {
                        task.setCompleted(completedCheck.isSelected());
                        setStyle(task.isCompleted() ? "-fx-strikethrough: true;" : "-fx-strikethrough: false;");
                        saveAllTasks();
                    }
                });
            }

            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                if (empty || task == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    // Row container
                    HBox row = new HBox(10);
                    row.setPadding(new Insets(10));
                    row.getStyleClass().add("task-card");


                    // Checkbox
                    CheckBox completedCheck = new CheckBox();
                    completedCheck.setSelected(task.isCompleted());

                    // Text VBox
                    VBox textBox = new VBox(3);
                    Label titleLabel = new Label(task.getTitle());
                    titleLabel.getStyleClass().add("task-title");
                    Label descLabel = new Label(task.getDescription());
                    descLabel.getStyleClass().add("task-desc");
                    Label metaLabel = new Label("[" + task.getType() + "] Due: " + (task.getDueDate() != null ? task.getDueDate() : "No date"));
                    metaLabel.getStyleClass().add("task-meta");
                    textBox.getChildren().addAll(titleLabel, descLabel, metaLabel);

                    // Delete button
                    Button deleteBtn = new Button("Delete");
                    deleteBtn.getStyleClass().add("delete-button");

                    HBox.setHgrow(textBox, Priority.ALWAYS);

                    // Strike-through if completed
                    if (task.isCompleted()) {
                        row.getStyleClass().add("task-completed");
                    }

                    row.getChildren().addAll(completedCheck, textBox, deleteBtn);
                    setGraphic(row);

                    // Interaction handlers
                    completedCheck.setOnAction(e -> {
                        task.setCompleted(completedCheck.isSelected());
                        saveAllTasks();
                        updateItem(task, false); // refresh row
                    });

                    deleteBtn.setOnAction(e -> {
                        taskObservableList.remove(task);
                        saveAllTasks();
                    });
                }
            }
        });

        // Input layout
        HBox inputRow = new HBox(titleField, typeBox, datePicker, addButton);
        inputRow.getStyleClass().add("input-row");

        VBox inputCard = new VBox(descField, inputRow);
        inputCard.getStyleClass().add("input-card");

        root.getChildren().addAll(titleLabel, inputCard, taskListView);

        // Add button action
        addButton.setOnAction(e -> {
            String title = titleField.getText().trim();
            String desc = descField.getText().trim();
            String type = typeBox.getValue();
            LocalDate dueDate = datePicker.getValue();

            if (title.isEmpty() || type == null) {
                Alert alert = new Alert(Alert.AlertType.WARNING, "Please enter task title and type.");
                alert.showAndWait();
                return;
            }

            Task task = type.equals("Personal") ?
                    new PersonalTask(title, desc, dueDate) :
                    new WorkTask(title, desc, dueDate);

            taskObservableList.add(task);
            saveAllTasks();

            // Clear input fields
            titleField.clear();
            descField.clear();
            typeBox.setValue(null);
            datePicker.setValue(null);
        });

        // Scene and CSS
        Scene scene = new Scene(root, 800, 500);
        scene.getStylesheets().add(getClass().getResource("/application/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Task Manager App");
        stage.show();
    }

    // Save all tasks to file
    private void saveAllTasks() {
        try {
            FileTaskRepository fileRepo = (FileTaskRepository) repository;
            fileRepo.saveAll(taskObservableList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
