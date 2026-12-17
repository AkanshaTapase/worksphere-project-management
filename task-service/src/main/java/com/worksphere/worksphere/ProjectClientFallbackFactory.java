package com.worksphere.worksphere;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import com.worksphere.worksphere.dto.ProjectTaskEligibilityDTO;

@Component
public class ProjectClientFallbackFactory implements FallbackFactory<ProjectClient> {
    @Override
    public ProjectClient create(Throwable cause) {
        return (projectId, empId) -> new ProjectTaskEligibilityDTO(false, false, projectId, null, null);
    }
}
