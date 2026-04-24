package com.todo.todobackend.controller;

import com.todo.todobackend.dto.TodoRequest;
import com.todo.todobackend.dto.TodoResponse;
import com.todo.todobackend.model.Todo;
import com.todo.todobackend.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TodoController {

    private final TodoService todoService;

    // ============================================================
    //  GET /api/todos          → All todos (optionally filtered)
    //  GET /api/todos?completed=true
    //  GET /api/todos?priority=HIGH
    //  GET /api/todos?search=keyword
    // ============================================================
    @GetMapping
    public ResponseEntity<List<TodoResponse>> getTodos(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) Todo.Priority priority,
            @RequestParam(required = false) String search) {

        List<TodoResponse> todos;

        if (search != null && !search.isBlank()) {
            todos = todoService.searchTodos(search.trim());
        } else if (completed != null && priority != null) {
            // filter by both
            todos = todoService.getTodosByStatus(completed)
                    .stream()
                    .filter(t -> t.getPriority() == priority)
                    .toList();
        } else if (completed != null) {
            todos = todoService.getTodosByStatus(completed);
        } else if (priority != null) {
            todos = todoService.getTodosByPriority(priority);
        } else {
            todos = todoService.getAllTodos();
        }

        return ResponseEntity.ok(todos);
    }

    // ============================================================
    //  GET /api/todos/:id
    // ============================================================
    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodoById(@PathVariable Long id) {
        return ResponseEntity.ok(todoService.getTodoById(id));
    }

    // ============================================================
    //  POST /api/todos
    // ============================================================
    @PostMapping
    public ResponseEntity<TodoResponse> createTodo(@Valid @RequestBody TodoRequest request) {
        TodoResponse created = todoService.createTodo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ============================================================
    //  PUT /api/todos/:id
    // ============================================================
    @PutMapping("/{id}")
    public ResponseEntity<TodoResponse> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody TodoRequest request) {
        return ResponseEntity.ok(todoService.updateTodo(id, request));
    }

    // ============================================================
    //  PATCH /api/todos/:id/toggle  → Toggle completed flag
    // ============================================================
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<TodoResponse> toggleComplete(@PathVariable Long id) {
        return ResponseEntity.ok(todoService.toggleComplete(id));
    }

    // ============================================================
    //  DELETE /api/todos/:id
    // ============================================================
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return ResponseEntity.ok(Map.of("message", "Todo deleted successfully"));
    }

    // ============================================================
    //  DELETE /api/todos/completed  → Bulk-delete all completed
    // ============================================================
    @DeleteMapping("/completed")
    public ResponseEntity<Map<String, String>> deleteAllCompleted() {
        todoService.deleteAllCompleted();
        return ResponseEntity.ok(Map.of("message", "All completed todos deleted"));
    }
}
