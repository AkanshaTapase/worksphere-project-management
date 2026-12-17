package com.worksphere.worksphere;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.worksphere.worksphere.dto.ProjectResponseDTO;
import com.worksphere.worksphere.service.ProjectService;

@RestController
@RequestMapping("/api/employee/projects")
@PreAuthorize("hasRole('EMPLOYEE')")
public class EmployeeProjectController {
    private final ProjectService projectService;

    public EmployeeProjectController(ProjectService projectService) { this.projectService = projectService; }

    @GetMapping
    public ResponseEntity<List<ProjectResponseDTO>> getMyProjects(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(projectService.getForEmployee(jwt.getSubject()));
    }
}
