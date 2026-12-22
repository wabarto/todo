package pl.kurs.todo.domain;

import lombok.Getter;
import pl.kurs.todo.exception.ValidationException;

import java.time.LocalDateTime;

@Getter
public class Todo {
    private Long id;
    private String title;
    private final String description;
    private boolean completed;
    private final LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public Todo(Long id, String title, String description) {
        if (title == null || title.isBlank()) {
            throw new ValidationException("Title is required");
        }
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = false;
        this.createdAt = LocalDateTime.now();
    }

    public void assignId(Long newId) {
        if (this.id != null) {
            throw new IllegalStateException("Id is already assigned");
        }
        this.id = newId;
    }

    public void complete() { // Tell, Don't Ask
        if (this.completed) {
            throw new IllegalStateException("Task is already completed");
        }
        this.completed = true;
        this.completedAt = LocalDateTime.now();
    }


}
