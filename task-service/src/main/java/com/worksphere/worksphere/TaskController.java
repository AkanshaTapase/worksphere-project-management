package com.worksphere.worksphere;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.worksphere.worksphere.dto.TaskCreateRequestDTO;
import com.worksphere.worksphere.dto.TaskResponseDTO;
import com.worksphere.worksphere.dto.TaskUpdateRequestDTO;
import com.worksphere.worksphere.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/tasks")
@PreAuthorize("hasRole('ADMIN')")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) { this.taskService = taskService; }

    @GetMapping
    public ResponseEntity<List<TaskResponseDTO>> getAll() {
        return ResponseEntity.ok(taskService.getAll());
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<TaskResponseDTO>> getByProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(taskService.getByProject(projectId));
    }

    @PostMapping("/project/{projectId}")
    public ResponseEntity<TaskResponseDTO> create(
            @PathVariable Long projectId,
            @Valid @RequestBody TaskCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.create(projectId, request));
    }

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponseDTO> update(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskUpdateRequestDTO request) {
        return ResponseEntity.ok(taskService.update(taskId, request));
    }
}
