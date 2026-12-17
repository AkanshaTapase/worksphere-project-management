package com.worksphere.worksphere.dto;

import java.time.LocalDate;

import com.worksphere.worksphere.entity.TaskPriority;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TaskCreateRequestDTO {
    @NotBlank
    @Size(max = 160)
    private String title;
    @Size(max = 4000)
    private String description;
    private TaskPriority priority;
    @NotBlank
    private String assigneeEmpId;
    private LocalDate dueDate;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TaskPriority getPriority() { return priority; }
    public void setPriority(TaskPriority priority) { this.priority = priority; }
    public String getAssigneeEmpId() { return assigneeEmpId; }
    public void setAssigneeEmpId(String assigneeEmpId) { this.assigneeEmpId = assigneeEmpId; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
}
