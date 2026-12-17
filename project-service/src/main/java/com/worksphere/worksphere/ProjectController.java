package com.worksphere.worksphere;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.worksphere.worksphere.dto.ProjectMemberResponseDTO;
import com.worksphere.worksphere.dto.ProjectRequestDTO;
import com.worksphere.worksphere.dto.ProjectResponseDTO;
import com.worksphere.worksphere.service.ProjectService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/projects")
@PreAuthorize("hasRole('ADMIN')")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) { this.projectService = projectService; }

    @PostMapping
    public ResponseEntity<ProjectResponseDTO> create(
            @Valid @RequestBody ProjectRequestDTO request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.create(request, jwt.getSubject()));
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getAll() {
        return ResponseEntity.ok(projectService.getAll());
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> getById(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getById(projectId));
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponseDTO> update(
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectRequestDTO request) {
        return ResponseEntity.ok(projectService.update(projectId, request));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> archive(@PathVariable Long projectId) {
        projectService.archive(projectId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/members")
    public ResponseEntity<List<ProjectMemberResponseDTO>> getMembers(@PathVariable Long projectId) {
        return ResponseEntity.ok(projectService.getMembers(projectId));
    }

    @PostMapping("/{projectId}/members/{empId}")
    public ResponseEntity<ProjectMemberResponseDTO> addMember(
            @PathVariable Long projectId,
            @PathVariable String empId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.addMember(projectId, empId));
    }
}
