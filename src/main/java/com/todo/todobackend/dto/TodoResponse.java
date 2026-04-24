package com.todo.todobackend.dto;

import com.todo.todobackend.model.Todo;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO for returning a Todo item in responses.
 */
@Data
public class TodoResponse {

    private Long id;
    private String title;
    private String description;
    private boolean completed;
    private Todo.Priority priority;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime dueDate;

    public static TodoResponse fromEntity(Todo todo) {
        TodoResponse response = new TodoResponse();
        response.setId(todo.getId());
        response.setTitle(todo.getTitle());
        response.setDescription(todo.getDescription());
        response.setCompleted(todo.isCompleted());
        response.setPriority(todo.getPriority());
        response.setCreatedAt(todo.getCreatedAt());
        response.setUpdatedAt(todo.getUpdatedAt());
        response.setDueDate(todo.getDueDate());
        return response;
    }
}
