
package com.worksphere.worksphere.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

import com.worksphere.worksphere.dto.AdminEmployeeCreateRequestDTO;
import com.worksphere.worksphere.dto.AdminEmployeeOnboardResponseDTO;
import com.worksphere.worksphere.dto.EmployeeRequestDTO;
import com.worksphere.worksphere.dto.EmployeeResponseDTO;
import com.worksphere.worksphere.dto.ProjectMemberResponseDTO;
import com.worksphere.worksphere.dto.ProjectRequestDTO;
import com.worksphere.worksphere.dto.ProjectResponseDTO;
import com.worksphere.worksphere.dto.TaskCreateRequestDTO;
import com.worksphere.worksphere.dto.TaskResponseDTO;
import com.worksphere.worksphere.dto.TaskUpdateRequestDTO;
import com.worksphere.worksphere.service.AdminEmployeeService;
import com.worksphere.worksphere.service.EmployeeService;
import com.worksphere.worksphere.service.ProjectService;
import com.worksphere.worksphere.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminEmployeeService adminEmployeeService;
    private final EmployeeService employeeService;
    private final ProjectService projectService;
    private final TaskService taskService;

    public AdminController(
            AdminEmployeeService adminEmployeeService,
            EmployeeService employeeService,
            ProjectService projectService,
            TaskService taskService) {
        this.adminEmployeeService = adminEmployeeService;
        this.employeeService = employeeService;
        this.projectService = projectService;
        this.taskService = taskService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/employees")
    public ResponseEntity<AdminEmployeeOnboardResponseDTO> onboardEmployee(
            @Valid @RequestBody AdminEmployeeCreateRequestDTO request) {
        AdminEmployeeOnboardResponseDTO response = adminEmployeeService.onboardEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/employees")
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/employees/{empId}")
    public ResponseEntity<EmployeeResponseDTO> getEmployee(@PathVariable String empId) {
        return ResponseEntity.ok(employeeService.getEmployeeById(empId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/employees/{empId}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable String empId,
            @Valid @RequestBody EmployeeRequestDTO request) {
        return ResponseEntity.ok(employeeService.updateEmployee(empId, request));
    }

    // Deactivation preserves the employee record for later work history and assignments.
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/employees/{empId}")
    public ResponseEntity<Void> deactivateEmployee(@PathVariable String empId) {
        employeeService.deactivateEmployee(empId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/employees/{empId}/reactivate")
    public ResponseEntity<Void> reactivateEmployee(@PathVariable String empId) {
        employeeService.reactivateEmployee(empId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/projects")
    public ResponseEntity<ProjectResponseDTO> createProject(
            @Valid @RequestBody ProjectRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.create(request, jwt.getSubject()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/projects")
    public ResponseEntity<List<ProjectResponseDTO>> getProjects() {
        return ResponseEntity.ok(projectService.getAll());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/projects/{projectId}")
    public ResponseEntity<ProjectResponseDTO> getProject(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getById(projectId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/projects/{projectId}")
    public ResponseEntity<ProjectResponseDTO> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.update(projectId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/projects/{projectId}")
    public ResponseEntity<Void> archiveProject(@PathVariable Long projectId) {
        projectService.archive(projectId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/projects/{projectId}/members")
    public ResponseEntity<List<ProjectMemberResponseDTO>> getProjectMembers(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getMembers(projectId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/projects/{projectId}/members/{empId}")
    public ResponseEntity<ProjectMemberResponseDTO> addProjectMember(
            @PathVariable Long projectId,
            @PathVariable String empId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.addMember(projectId, empId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/projects/{projectId}/members/{empId}")
    public ResponseEntity<Void> removeProjectMember(
            @PathVariable Long projectId,
            @PathVariable String empId) {
        projectService.removeMember(projectId, empId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<TaskResponseDTO> createTask(
            @PathVariable Long projectId,
            @Valid @RequestBody TaskCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taskService.create(projectId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/projects/{projectId}/tasks")
    public ResponseEntity<List<TaskResponseDTO>> getProjectTasks(@PathVariable Long projectId) {
        return ResponseEntity.ok(taskService.getByProject(projectId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/tasks")
    public ResponseEntity<List<TaskResponseDTO>> getTasks() {
        return ResponseEntity.ok(taskService.getAll());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/tasks/{taskId}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskUpdateRequestDTO request) {
        return ResponseEntity.ok(taskService.update(taskId, request));
    }

}
