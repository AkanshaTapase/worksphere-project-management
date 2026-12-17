package com.worksphere.worksphere.dto;

import com.worksphere.worksphere.entity.TaskStatus;

import jakarta.validation.constraints.NotNull;

public class TaskStatusUpdateRequestDTO {
    @NotNull
    private TaskStatus status;

    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
}
