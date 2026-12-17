package com.worksphere.worksphere.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.worksphere.worksphere.entity.TaskPriority;
import com.worksphere.worksphere.entity.TaskStatus;

public class TaskResponseDTO {
    private Long id;
    private Long projectId;
    private String projectCode;
    private String projectName;
    private String title;
    private String description;
    private TaskPriority priority;
    private TaskStatus status;
    private String assigneeEmpId;
    private String assigneeName;
    private LocalDate dueDate;
    private Instant createdAt;
    private Instant updatedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getProjectCode() { return projectCode; }
    public void setProjectCode(String projectCode) { this.projectCode = projectCode; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TaskPriority getPriority() { return priority; }
    public void setPriority(TaskPriority priority) { this.priority = priority; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public String getAssigneeEmpId() { return assigneeEmpId; }
    public void setAssigneeEmpId(String assigneeEmpId) { this.assigneeEmpId = assigneeEmpId; }
    public String getAssigneeName() { return assigneeName; }
    public void setAssigneeName(String assigneeName) { this.assigneeName = assigneeName; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
