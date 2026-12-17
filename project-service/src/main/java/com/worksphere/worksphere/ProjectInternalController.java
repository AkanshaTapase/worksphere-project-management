package com.worksphere.worksphere;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.worksphere.worksphere.dto.ProjectTaskEligibilityDTO;
import com.worksphere.worksphere.service.ProjectService;

@RestController
@RequestMapping("/internal/projects")
@PreAuthorize("hasRole('ADMIN')")
public class ProjectInternalController {
    private final ProjectService projectService;

    public ProjectInternalController(ProjectService projectService) { this.projectService = projectService; }

    @GetMapping("/{projectId}/members/{empId}/eligibility")
    public ResponseEntity<ProjectTaskEligibilityDTO> taskEligibility(
            @PathVariable Long projectId,
            @PathVariable String empId) {
        return ResponseEntity.ok(projectService.taskEligibility(projectId, empId));
    }
}
