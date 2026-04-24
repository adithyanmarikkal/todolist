package com.todo.todobackend.dto;

import com.todo.todobackend.model.Todo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for creating or updating a Todo item.
 */
@Data
public class TodoRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    private boolean completed = false;

    private Todo.Priority priority = Todo.Priority.MEDIUM;

    private LocalDateTime dueDate;
}
