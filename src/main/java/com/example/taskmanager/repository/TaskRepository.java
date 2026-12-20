package com.example.taskmanager.repository;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * No implementation needed: Spring Data JPA generates it at startup.
 * JpaRepository already gives us save, findById, findAll, deleteById, existsById, count...
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    // Derived query: Spring builds the SQL from the method name
    // -> SELECT * FROM tasks WHERE status = ? ORDER BY created_at DESC
    List<Task> findByStatusOrderByCreatedAtDesc(TaskStatus status);

    // The to-do list: everything not finished, oldest first
    List<Task> findByStatusNotOrderByCreatedAtAsc(TaskStatus status);

    List<Task> findByTitleContainingIgnoreCase(String keyword);
}
