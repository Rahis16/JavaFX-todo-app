package model;

import java.time.LocalDate;

public abstract class Task {
    protected String title;
    protected String description;
    protected LocalDate dueDate;
    protected boolean completed;  // NEW FIELD

    public Task(String title, String description, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.completed = false;
    }

    // Getter & Setter
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public abstract String getType();
}
