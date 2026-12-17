package com.worksphere.worksphere.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.worksphere.worksphere.IdentityClient;
import com.worksphere.worksphere.ProjectClient;
import com.worksphere.worksphere.dto.EmployeeDirectoryDTO;
import com.worksphere.worksphere.dto.ProjectTaskEligibilityDTO;
import com.worksphere.worksphere.dto.TaskCreateRequestDTO;
import com.worksphere.worksphere.dto.TaskResponseDTO;
import com.worksphere.worksphere.dto.TaskStatusUpdateRequestDTO;
import com.worksphere.worksphere.dto.TaskUpdateRequestDTO;
import com.worksphere.worksphere.entity.TaskPriority;
import com.worksphere.worksphere.entity.WorkTask;
import com.worksphere.worksphere.exception.BusinessRuleViolationException;
import com.worksphere.worksphere.exception.DownstreamServiceException;
import com.worksphere.worksphere.exception.ResourceNotFoundException;
import com.worksphere.worksphere.repository.WorkTaskRepository;

@Service
@Transactional(readOnly = true)
public class TaskService {
    private final WorkTaskRepository taskRepository;
    private final IdentityClient identityClient;
    private final ProjectClient projectClient;

    public TaskService(WorkTaskRepository taskRepository, IdentityClient identityClient, ProjectClient projectClient) {
        this.taskRepository = taskRepository;
        this.identityClient = identityClient;
        this.projectClient = projectClient;
    }

    @Transactional
    public TaskResponseDTO create(Long projectId, TaskCreateRequestDTO request) {
        ProjectTaskEligibilityDTO project = getProjectEligibility(projectId, request.getAssigneeEmpId());
        if (!project.eligible()) {
            throw new BusinessRuleViolationException("The task assignee must be a member of an open project");
        }
        EmployeeDirectoryDTO employee = getActiveEmployee(request.getAssigneeEmpId());

        WorkTask task = new WorkTask();
        task.setProjectId(project.projectId());
        task.setProjectCode(project.projectCode());
        task.setProjectName(project.projectName());
        setAssignee(task, employee);
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription() == null ? null : request.getDescription().trim());
        task.setPriority(request.getPriority() == null ? TaskPriority.MEDIUM : request.getPriority());
        task.setDueDate(request.getDueDate());
        return toResponse(taskRepository.save(task));
    }

    public List<TaskResponseDTO> getAll() {
        return taskRepository.findAllByOrderByDueDateAsc().stream().map(this::toResponse).toList();
    }

    public List<TaskResponseDTO> getByProject(Long projectId) {
        return taskRepository.findByProjectIdOrderByDueDateAsc(projectId).stream().map(this::toResponse).toList();
    }

    public List<TaskResponseDTO> getForEmployee(String email) {
        EmployeeDirectoryDTO employee = getActiveEmployeeByEmail(email);
        return taskRepository.findByAssigneeEmpIdOrderByDueDateAsc(employee.getEmpId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public TaskResponseDTO update(Long taskId, TaskUpdateRequestDTO request) {
        WorkTask task = findTask(taskId);
        ProjectTaskEligibilityDTO project = getProjectEligibility(task.getProjectId(), request.getAssigneeEmpId());
        if (!project.eligible()) {
            throw new BusinessRuleViolationException("The task assignee must be a member of an open project");
        }
        EmployeeDirectoryDTO employee = getActiveEmployee(request.getAssigneeEmpId());
        task.setProjectCode(project.projectCode());
        task.setProjectName(project.projectName());
        setAssignee(task, employee);
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription() == null ? null : request.getDescription().trim());
        task.setPriority(request.getPriority() == null ? TaskPriority.MEDIUM : request.getPriority());
        task.setDueDate(request.getDueDate());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        return toResponse(task);
    }

    @Transactional
    public TaskResponseDTO updateEmployeeStatus(Long taskId, String email, TaskStatusUpdateRequestDTO request) {
        WorkTask task = findTask(taskId);
        EmployeeDirectoryDTO employee = getActiveEmployeeByEmail(email);
        if (!task.getAssigneeEmpId().equals(employee.getEmpId())) {
            throw new AccessDeniedException("You can only update tasks assigned to your account");
        }
        task.setStatus(request.getStatus());
        return toResponse(task);
    }

    private WorkTask findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
    }

    private ProjectTaskEligibilityDTO getProjectEligibility(Long projectId, String empId) {
        ProjectTaskEligibilityDTO response = projectClient.getEligibility(projectId, empId);
        if (!response.available()) throw new DownstreamServiceException("Project service is unavailable");
        return response;
    }

    private EmployeeDirectoryDTO getActiveEmployee(String empId) {
        EmployeeDirectoryDTO response = identityClient.getEmployee(empId);
        if (!response.isAvailable()) throw new DownstreamServiceException("Identity service is unavailable");
        if (!response.isActive()) throw new BusinessRuleViolationException("Tasks can only be assigned to active employees");
        return response;
    }

    private EmployeeDirectoryDTO getActiveEmployeeByEmail(String email) {
        EmployeeDirectoryDTO response = identityClient.getEmployeeByEmail(normalizeEmail(email));
        if (!response.isAvailable()) throw new DownstreamServiceException("Identity service is unavailable");
        if (!response.isActive()) throw new AccessDeniedException("Employee account is disabled or has no employee profile");
        return response;
    }

    private void setAssignee(WorkTask task, EmployeeDirectoryDTO employee) {
        task.setAssigneeEmpId(employee.getEmpId());
        task.setAssigneeName(employee.getName());
        task.setAssigneeEmail(normalizeEmail(employee.getEmail()));
    }

    private String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    private TaskResponseDTO toResponse(WorkTask task) {
        TaskResponseDTO dto = new TaskResponseDTO();
        dto.setId(task.getId());
        dto.setProjectId(task.getProjectId());
        dto.setProjectCode(task.getProjectCode());
        dto.setProjectName(task.getProjectName());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setPriority(task.getPriority());
        dto.setStatus(task.getStatus());
        dto.setAssigneeEmpId(task.getAssigneeEmpId());
        dto.setAssigneeName(task.getAssigneeName());
        dto.setDueDate(task.getDueDate());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());
        return dto;
    }
}
