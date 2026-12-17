package com.worksphere.worksphere;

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

import com.worksphere.worksphere.dto.TaskResponseDTO;
import com.worksphere.worksphere.dto.TaskStatusUpdateRequestDTO;
import com.worksphere.worksphere.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employee/tasks")
@PreAuthorize("hasRole('EMPLOYEE')")
public class EmployeeTaskController {
    private final TaskService taskService;

    public EmployeeTaskController(TaskService taskService) { this.taskService = taskService; }

    @GetMapping
    public ResponseEntity<List<TaskResponseDTO>> getMine(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(taskService.getForEmployee(jwt.getSubject()));
    }

    @PatchMapping("/{taskId}/status")
    public ResponseEntity<TaskResponseDTO> updateStatus(
            @PathVariable Long taskId,
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TaskStatusUpdateRequestDTO request) {
        return ResponseEntity.ok(taskService.updateEmployeeStatus(taskId, jwt.getSubject(), request));
    }
}
