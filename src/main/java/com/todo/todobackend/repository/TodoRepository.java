package com.todo.todobackend.repository;

import com.todo.todobackend.model.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    // Find all todos by completion status
    List<Todo> findByCompleted(boolean completed);

    // Find all todos by priority
    List<Todo> findByPriority(Todo.Priority priority);

    // Find todos containing keyword in title or description
    @Query("SELECT t FROM Todo t WHERE " +
           "LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Todo> searchByKeyword(String keyword);

    // Find by completed and priority
    List<Todo> findByCompletedAndPriority(boolean completed, Todo.Priority priority);
}
