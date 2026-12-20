package com.example.taskmanager.controller;

import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskStatus;
import com.example.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    // CREATE  -> POST /api/tasks
    @PostMapping
    public ResponseEntity<Task> create(@Valid @RequestBody TaskRequest req) {
        Task saved = service.create(req);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved); // 201 Created
    }

    // READ ALL (optional filter) -> GET /api/tasks?status=TODO
    @GetMapping
    public List<Task> getAll(@RequestParam(required = false) TaskStatus status) {
        return service.findAll(status);
    }

    // TO-DO LIST -> GET /api/tasks/todo
    @GetMapping("/todo")
    public List<Task> todo() {
        return service.todoList();
    }

    // SEARCH -> GET /api/tasks/search?q=report
    @GetMapping("/search")
    public List<Task> search(@RequestParam String q) {
        return service.search(q);
    }

    // READ ONE -> GET /api/tasks/1
    @GetMapping("/{id}")
    public Task getOne(@PathVariable Long id) {
        return service.findById(id);
    }

    // UPDATE (full) -> PUT /api/tasks/1
    @PutMapping("/{id}")
    public Task update(@PathVariable Long id, @Valid @RequestBody TaskRequest req) {
        return service.update(id, req);
    }

    // UPDATE (just status) -> PATCH /api/tasks/1/status?value=DONE
    @PatchMapping("/{id}/status")
    public Task updateStatus(@PathVariable Long id, @RequestParam("value") TaskStatus status) {
        return service.updateStatus(id, status);
    }

    // DELETE -> DELETE /api/tasks/1
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
