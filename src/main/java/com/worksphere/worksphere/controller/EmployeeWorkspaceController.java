package com.worksphere.worksphere.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.worksphere.worksphere.dto.ProjectResponseDTO;
import com.worksphere.worksphere.dto.TaskResponseDTO;
import com.worksphere.worksphere.dto.TaskStatusUpdateRequestDTO;
import com.worksphere.worksphere.service.ProjectService;
import com.worksphere.worksphere.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employee")
@PreAuthorize("hasRole('EMPLOYEE')")
public class EmployeeWorkspaceController {
    private final ProjectService projectService;
    private final TaskService taskService;

    public EmployeeWorkspaceController(ProjectService projectService, TaskService taskService) {
        this.projectService = projectService;
        this.taskService = taskService;
    }

    @GetMapping("/projects")
    public ResponseEntity<List<ProjectResponseDTO>> getMyProjects(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(projectService.getForEmployee(jwt.getSubject()));
    }

    @GetMapping("/tasks")
    public ResponseEntity<List<TaskResponseDTO>> getMyTasks(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(taskService.getForEmployee(jwt.getSubject()));
    }

    @PatchMapping("/tasks/{taskId}/status")
    public ResponseEntity<TaskResponseDTO> updateMyTaskStatus(
            @PathVariable Long taskId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TaskStatusUpdateRequestDTO request) {
        return ResponseEntity.ok(taskService.updateEmployeeStatus(taskId, jwt.getSubject(), request));
    }
}
