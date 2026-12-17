package com.worksphere.worksphere.dto;

import java.time.LocalDate;

import com.worksphere.worksphere.entity.ProjectStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ProjectRequestDTO {
    @NotBlank
    @Pattern(regexp = "[A-Za-z0-9_-]{2,32}", message = "Project code must be 2 to 32 letters, numbers, underscores, or hyphens")
    private String code;
    @NotBlank
    @Size(max = 120)
    private String name;
    @Size(max = 4000)
    private String description;
    private ProjectStatus status;
    private LocalDate startDate;
    private LocalDate endDate;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ProjectStatus getStatus() { return status; }
    public void setStatus(ProjectStatus status) { this.status = status; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
