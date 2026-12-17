package com.worksphere.worksphere.dto;

public record ProjectTaskEligibilityDTO(
        boolean available,
        boolean eligible,
        Long projectId,
        String projectCode,
        String projectName) { }
