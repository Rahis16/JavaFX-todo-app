package model;

import java.time.LocalDate;

public class PersonalTask extends Task {
    public PersonalTask(String title, String description, LocalDate dueDate) {
        super(title, description, dueDate);
    }

    @Override
    public String getType() {
        return "Personal";
    }
}
