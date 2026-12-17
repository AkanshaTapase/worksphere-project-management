package com.worksphere.worksphere.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.worksphere.worksphere.dto.ProjectMemberResponseDTO;
import com.worksphere.worksphere.dto.ProjectRequestDTO;
import com.worksphere.worksphere.dto.ProjectResponseDTO;
import com.worksphere.worksphere.entity.Employee;
import com.worksphere.worksphere.entity.Project;
import com.worksphere.worksphere.entity.ProjectMembership;
import com.worksphere.worksphere.entity.ProjectStatus;
import com.worksphere.worksphere.entity.TaskStatus;
import com.worksphere.worksphere.exception.BusinessRuleViolationException;
import com.worksphere.worksphere.exception.ResourceNotFoundException;
import com.worksphere.worksphere.repository.EmployeeRepository;
import com.worksphere.worksphere.repository.ProjectMembershipRepository;
import com.worksphere.worksphere.repository.ProjectRepository;
import com.worksphere.worksphere.repository.WorkTaskRepository;

@Service
@Transactional(readOnly = true)
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMembershipRepository membershipRepository;
    private final EmployeeRepository employeeRepository;
    private final WorkTaskRepository taskRepository;

    public ProjectService(ProjectRepository projectRepository,
            ProjectMembershipRepository membershipRepository,
            EmployeeRepository employeeRepository,
            WorkTaskRepository taskRepository) {
        this.projectRepository = projectRepository;
        this.membershipRepository = membershipRepository;
        this.employeeRepository = employeeRepository;
        this.taskRepository = taskRepository;
    }

    @Transactional
    public ProjectResponseDTO create(ProjectRequestDTO request, String creatorEmail) {
        String code = normalizeCode(request.getCode());
        if (projectRepository.existsByCode(code)) {
            throw new BusinessRuleViolationException("Project code already exists: " + code);
        }
        validateDates(request);
        Project project = new Project();
        apply(project, request, code);
        project.setStatus(request.getStatus() == null ? ProjectStatus.PLANNED : request.getStatus());
        project.setCreatedByEmail(creatorEmail.trim().toLowerCase(Locale.ROOT));
        return toResponse(projectRepository.save(project));
    }

    public List<ProjectResponseDTO> getAll() {
        return projectRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    public ProjectResponseDTO getById(Long id) { return toResponse(findProject(id)); }

    public List<ProjectResponseDTO> getForEmployee(String email) {
        Employee employee = employeeRepository.findByUser_Email(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"));
        if (employee.getUser() == null || !employee.getUser().isEnabled()) {
            throw new AccessDeniedException("Employee account is disabled");
        }
        return membershipRepository.findByEmployee_User_EmailOrderByProject_Name(normalizeEmail(email))
                .stream().map(membership -> toResponse(membership.getProject())).toList();
    }

    @Transactional
    public ProjectResponseDTO update(Long id, ProjectRequestDTO request) {
        Project project = findProject(id);
        String code = normalizeCode(request.getCode());
        if (!project.getCode().equals(code) && projectRepository.existsByCode(code)) {
            throw new BusinessRuleViolationException("Project code already exists: " + code);
        }
        validateDates(request);
        apply(project, request, code);
        if (request.getStatus() != null) {
            if (request.getStatus() == ProjectStatus.COMPLETED
                    && taskRepository.existsByProject_IdAndStatusNot(id, TaskStatus.DONE)) {
                throw new BusinessRuleViolationException("Complete or reassign every task before completing the project");
            }
            project.setStatus(request.getStatus());
        }
        return toResponse(project);
    }

    @Transactional
    public void archive(Long id) {
        Project project = findProject(id);
        project.setStatus(ProjectStatus.ARCHIVED);
    }

    @Transactional
    public ProjectMemberResponseDTO addMember(Long projectId, String empId) {
        Project project = findProject(projectId);
        if (project.getStatus() == ProjectStatus.ARCHIVED || project.getStatus() == ProjectStatus.COMPLETED) {
            throw new BusinessRuleViolationException("Cannot add members to a completed or archived project");
        }
        Employee employee = employeeRepository.findByEmpId(empId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + empId));
        if (employee.getUser() == null || !employee.getUser().isEnabled()) {
            throw new BusinessRuleViolationException("Only active employee accounts can join a project");
        }
        if (membershipRepository.existsByProject_IdAndEmployee_Id(projectId, employee.getId())) {
            throw new BusinessRuleViolationException("Employee is already assigned to this project");
        }
        ProjectMembership membership = new ProjectMembership();
        membership.setProject(project);
        membership.setEmployee(employee);
        return toMemberResponse(membershipRepository.save(membership));
    }

    @Transactional
    public void removeMember(Long projectId, String empId) {
        ProjectMembership membership = membershipRepository.findByProject_IdAndEmployee_EmpId(projectId, empId)
                .orElseThrow(() -> new ResourceNotFoundException("Project membership not found"));
        if (taskRepository.existsByProject_IdAndAssignee_IdAndStatusNot(
                projectId, membership.getEmployee().getId(), TaskStatus.DONE)) {
            throw new BusinessRuleViolationException("Complete or reassign the employee's open tasks before removing them");
        }
        membershipRepository.delete(membership);
    }

    public List<ProjectMemberResponseDTO> getMembers(Long projectId) {
        findProject(projectId);
        return membershipRepository.findByProject_IdOrderByEmployee_Name(projectId)
                .stream().map(this::toMemberResponse).toList();
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + id));
    }

    private void apply(Project project, ProjectRequestDTO request, String code) {
        project.setCode(code);
        project.setName(request.getName().trim());
        project.setDescription(request.getDescription() == null ? null : request.getDescription().trim());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
    }

    private void validateDates(ProjectRequestDTO request) {
        if (request.getStartDate() != null && request.getEndDate() != null
                && request.getEndDate().isBefore(request.getStartDate())) {
            throw new BusinessRuleViolationException("Project end date cannot be before its start date");
        }
    }

    private String normalizeCode(String code) { return code.trim().toUpperCase(Locale.ROOT); }
    private String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    private ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO dto = new ProjectResponseDTO();
        dto.setId(project.getId());
        dto.setCode(project.getCode());
        dto.setName(project.getName());
        dto.setDescription(project.getDescription());
        dto.setStatus(project.getStatus());
        dto.setStartDate(project.getStartDate());
        dto.setEndDate(project.getEndDate());
        dto.setCreatedByEmail(project.getCreatedByEmail());
        dto.setCreatedAt(project.getCreatedAt());
        dto.setUpdatedAt(project.getUpdatedAt());
        dto.setMembers(membershipRepository.findByProject_IdOrderByEmployee_Name(project.getId())
                .stream().map(this::toMemberResponse).toList());
        return dto;
    }

    private ProjectMemberResponseDTO toMemberResponse(ProjectMembership membership) {
        ProjectMemberResponseDTO dto = new ProjectMemberResponseDTO();
        dto.setEmpId(membership.getEmployee().getEmpId());
        dto.setName(membership.getEmployee().getName());
        dto.setEmail(membership.getEmployee().getEmail());
        dto.setAssignedAt(membership.getAssignedAt());
        return dto;
    }
}
