package com.example.taskmanager.service;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.exception.TaskNotFoundException;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskStatus;
import com.example.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository repository;

    // Constructor injection: Spring passes in the repository
    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    // ---------- CREATE ----------
    public Task create(TaskRequest req) {
        Task task = new Task(req.title(), req.description(), req.priority(), req.dueDate());
        if (req.status() != null) {
            task.setStatus(req.status());
        }
        return repository.save(task); // INSERT
    }

    // ---------- READ ----------
    @Transactional(readOnly = true)
    public List<Task> findAll(TaskStatus status) {
        if (status == null) {
            return repository.findAll();
        }
        return repository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional(readOnly = true)
    public Task findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    /** The to-do list: all tasks that are not DONE, oldest created first. */
    @Transactional(readOnly = true)
    public List<Task> todoList() {
        return repository.findByStatusNotOrderByCreatedAtAsc(TaskStatus.DONE);
    }

    @Transactional(readOnly = true)
    public List<Task> search(String keyword) {
        return repository.findByTitleContainingIgnoreCase(keyword);
    }

    // ---------- UPDATE ----------
    public Task update(Long id, TaskRequest req) {
        Task task = findById(id);
        task.setTitle(req.title());
        task.setDescription(req.description());
        if (req.status() != null) task.setStatus(req.status());
        if (req.priority() != null) task.setPriority(req.priority());
        task.setDueDate(req.dueDate());
        return task; // managed entity: Hibernate auto-UPDATEs on commit (dirty checking)
    }

    public Task updateStatus(Long id, TaskStatus status) {
        Task task = findById(id);
        task.setStatus(status);
        return task;
    }

    // ---------- DELETE ----------
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
