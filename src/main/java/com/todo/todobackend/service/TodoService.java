package com.todo.todobackend.service;

import com.todo.todobackend.dto.TodoRequest;
import com.todo.todobackend.dto.TodoResponse;
import com.todo.todobackend.exception.TodoNotFoundException;
import com.todo.todobackend.model.Todo;
import com.todo.todobackend.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TodoService {

    private final TodoRepository todoRepository;

    // ------------------- CREATE -------------------

    public TodoResponse createTodo(TodoRequest request) {
        Todo todo = new Todo();
        mapRequestToEntity(request, todo);
        Todo saved = todoRepository.save(todo);
        return TodoResponse.fromEntity(saved);
    }

    // ------------------- READ -------------------

    @Transactional(readOnly = true)
    public List<TodoResponse> getAllTodos() {
        return todoRepository.findAll()
                .stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TodoResponse getTodoById(Long id) {
        Todo todo = findOrThrow(id);
        return TodoResponse.fromEntity(todo);
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> getTodosByStatus(boolean completed) {
        return todoRepository.findByCompleted(completed)
                .stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> getTodosByPriority(Todo.Priority priority) {
        return todoRepository.findByPriority(priority)
                .stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> searchTodos(String keyword) {
        return todoRepository.searchByKeyword(keyword)
                .stream()
                .map(TodoResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // ------------------- UPDATE -------------------

    public TodoResponse updateTodo(Long id, TodoRequest request) {
        Todo todo = findOrThrow(id);
        mapRequestToEntity(request, todo);
        Todo updated = todoRepository.save(todo);
        return TodoResponse.fromEntity(updated);
    }

    public TodoResponse toggleComplete(Long id) {
        Todo todo = findOrThrow(id);
        todo.setCompleted(!todo.isCompleted());
        Todo updated = todoRepository.save(todo);
        return TodoResponse.fromEntity(updated);
    }

    // ------------------- DELETE -------------------

    public void deleteTodo(Long id) {
        findOrThrow(id); // ensure it exists
        todoRepository.deleteById(id);
    }

    public void deleteAllCompleted() {
        List<Todo> completed = todoRepository.findByCompleted(true);
        todoRepository.deleteAll(completed);
    }

    // ------------------- HELPERS -------------------

    private Todo findOrThrow(Long id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
    }

    private void mapRequestToEntity(TodoRequest request, Todo todo) {
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());
        todo.setCompleted(request.isCompleted());
        todo.setPriority(request.getPriority() != null ? request.getPriority() : Todo.Priority.MEDIUM);
        todo.setDueDate(request.getDueDate());
    }
}
