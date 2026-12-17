package com.worksphere.worksphere;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.worksphere.worksphere.dto.ProjectTaskEligibilityDTO;

@FeignClient(name = "project-service", configuration = FeignBearerTokenConfiguration.class,
        fallbackFactory = ProjectClientFallbackFactory.class)
public interface ProjectClient {
    @GetMapping("/internal/projects/{projectId}/members/{empId}/eligibility")
    ProjectTaskEligibilityDTO getEligibility(
            @PathVariable("projectId") Long projectId,
            @PathVariable("empId") String empId);
}
