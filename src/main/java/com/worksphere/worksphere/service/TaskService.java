package com.worksphere.worksphere.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.worksphere.worksphere.dto.TaskCreateRequestDTO;
import com.worksphere.worksphere.dto.TaskResponseDTO;
import com.worksphere.worksphere.dto.TaskStatusUpdateRequestDTO;
import com.worksphere.worksphere.dto.TaskUpdateRequestDTO;
import com.worksphere.worksphere.entity.Employee;
import com.worksphere.worksphere.entity.Project;
import com.worksphere.worksphere.entity.ProjectStatus;
import com.worksphere.worksphere.entity.TaskPriority;
import com.worksphere.worksphere.entity.WorkTask;
import com.worksphere.worksphere.exception.BusinessRuleViolationException;
import com.worksphere.worksphere.exception.ResourceNotFoundException;
import com.worksphere.worksphere.repository.EmployeeRepository;
import com.worksphere.worksphere.repository.ProjectMembershipRepository;
import com.worksphere.worksphere.repository.ProjectRepository;
import com.worksphere.worksphere.repository.WorkTaskRepository;

@Service
@Transactional(readOnly = true)
public class TaskService {
    private final WorkTaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMembershipRepository membershipRepository;
    private final EmployeeRepository employeeRepository;

    public TaskService(WorkTaskRepository taskRepository,
            ProjectRepository projectRepository,
            ProjectMembershipRepository membershipRepository,
            EmployeeRepository employeeRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.membershipRepository = membershipRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public TaskResponseDTO create(Long projectId, TaskCreateRequestDTO request) {
        Project project = findProject(projectId);
        ensureProjectAcceptsTasks(project);
        Employee assignee = findActiveEmployee(request.getAssigneeEmpId());
        ensureMember(projectId, assignee);

        WorkTask task = new WorkTask();
        task.setProject(project);
        task.setAssignee(assignee);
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
        findProject(projectId);
        return taskRepository.findByProject_IdOrderByDueDateAsc(projectId).stream().map(this::toResponse).toList();
    }

    public List<TaskResponseDTO> getForEmployee(String email) {
        String normalizedEmail = normalizeEmail(email);
        Employee employee = employeeRepository.findByUser_Email(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"));
        if (employee.getUser() == null || !employee.getUser().isEnabled()) {
            throw new org.springframework.security.access.AccessDeniedException("Employee account is disabled");
        }
        return taskRepository.findByAssignee_User_EmailOrderByDueDateAsc(normalizedEmail)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public TaskResponseDTO update(Long taskId, TaskUpdateRequestDTO request) {
        WorkTask task = findTask(taskId);
        ensureProjectAcceptsTasks(task.getProject());
        Employee assignee = findActiveEmployee(request.getAssigneeEmpId());
        ensureMember(task.getProject().getId(), assignee);
        task.setAssignee(assignee);
        task.setTitle(request.getTitle().trim());
        task.setDescription(request.getDescription() == null ? null : request.getDescription().trim());
        task.setPriority(request.getPriority() == null ? TaskPriority.MEDIUM : request.getPriority());
        task.setDueDate(request.getDueDate());
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        return toResponse(task);
    }

    @Transactional
    public TaskResponseDTO updateEmployeeStatus(Long taskId, String email, TaskStatusUpdateRequestDTO request) {
        WorkTask task = findTask(taskId);
        String normalizedEmail = normalizeEmail(email);
        if (task.getAssignee().getUser() == null
                || !normalizeEmail(task.getAssignee().getUser().getEmail()).equals(normalizedEmail)
                || !task.getAssignee().getUser().isEnabled()) {
            throw new AccessDeniedException("You can only update tasks assigned to your active account");
        }
        task.setStatus(request.getStatus());
        return toResponse(task);
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
    }

    private WorkTask findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found: " + id));
    }

    private Employee findActiveEmployee(String empId) {
        Employee employee = employeeRepository.findByEmpId(empId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + empId));
        if (employee.getUser() == null || !employee.getUser().isEnabled()) {
            throw new BusinessRuleViolationException("Tasks can only be assigned to active employee accounts");
        }
        return employee;
    }

    private void ensureMember(Long projectId, Employee employee) {
        if (!membershipRepository.existsByProject_IdAndEmployee_Id(projectId, employee.getId())) {
            throw new BusinessRuleViolationException("The task assignee must be a member of the project");
        }
    }

    private void ensureProjectAcceptsTasks(Project project) {
        if (project.getStatus() == ProjectStatus.ARCHIVED || project.getStatus() == ProjectStatus.COMPLETED) {
            throw new BusinessRuleViolationException("Cannot create or change tasks in a completed or archived project");
        }
    }

    private String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    private TaskResponseDTO toResponse(WorkTask task) {
        TaskResponseDTO dto = new TaskResponseDTO();
        dto.setId(task.getId());
        dto.setProjectId(task.getProject().getId());
        dto.setProjectCode(task.getProject().getCode());
        dto.setProjectName(task.getProject().getName());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setPriority(task.getPriority());
        dto.setStatus(task.getStatus());
        dto.setAssigneeEmpId(task.getAssignee().getEmpId());
        dto.setAssigneeName(task.getAssignee().getName());
        dto.setDueDate(task.getDueDate());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());
        return dto;
    }
}
