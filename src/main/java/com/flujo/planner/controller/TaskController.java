package com.flujo.planner.controller;

import com.flujo.planner.dto.TaskDTO;
import com.flujo.planner.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public ResponseEntity<List<TaskDTO>> getTasks(Authentication authentication) {
        return ResponseEntity.ok(taskService.getUserTasks(authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<TaskDTO> createTask(@Valid @RequestBody TaskDTO taskDTO, Authentication authentication) {
        return ResponseEntity.ok(taskService.createTask(taskDTO, authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> updateTask(@PathVariable Long id,@Valid  @RequestBody TaskDTO taskDTO, Authentication authentication) {
        return ResponseEntity.ok(taskService.updateTask(id, taskDTO, authentication.getName()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskDTO> updateTaskStatus(@PathVariable Long id, @RequestBody TaskDTO taskDTO, Authentication authentication) {
        return ResponseEntity.ok(taskService.updateTaskStatus(id, taskDTO.status(), authentication.getName())
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id, Authentication authentication) {
        taskService.deleteTask(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
