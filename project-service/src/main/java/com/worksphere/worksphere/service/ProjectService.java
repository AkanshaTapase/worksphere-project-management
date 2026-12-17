package com.worksphere.worksphere.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import com.worksphere.worksphere.EmployeeDirectoryClient;
import com.worksphere.worksphere.dto.EmployeeDirectoryDTO;
import com.worksphere.worksphere.dto.ProjectMemberResponseDTO;
import com.worksphere.worksphere.dto.ProjectRequestDTO;
import com.worksphere.worksphere.dto.ProjectResponseDTO;
import com.worksphere.worksphere.dto.ProjectTaskEligibilityDTO;
import com.worksphere.worksphere.entity.Project;
import com.worksphere.worksphere.entity.ProjectMembership;
import com.worksphere.worksphere.entity.ProjectStatus;
import com.worksphere.worksphere.exception.BusinessRuleViolationException;
import com.worksphere.worksphere.exception.DownstreamServiceException;
import com.worksphere.worksphere.exception.ResourceNotFoundException;
import com.worksphere.worksphere.repository.ProjectMembershipRepository;
import com.worksphere.worksphere.repository.ProjectRepository;

@Service
@Transactional(readOnly = true)
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMembershipRepository membershipRepository;
    private final EmployeeDirectoryClient employeeDirectoryClient;

    public ProjectService(ProjectRepository projectRepository,
            ProjectMembershipRepository membershipRepository,
            EmployeeDirectoryClient employeeDirectoryClient) {
        this.projectRepository = projectRepository;
        this.membershipRepository = membershipRepository;
        this.employeeDirectoryClient = employeeDirectoryClient;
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
        project.setCreatedByEmail(normalizeEmail(creatorEmail));
        return toResponse(projectRepository.save(project));
    }

    public List<ProjectResponseDTO> getAll() {
        return projectRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toResponse).toList();
    }

    public ProjectResponseDTO getById(Long id) { return toResponse(findProject(id)); }

    public List<ProjectResponseDTO> getForEmployee(String email) {
        EmployeeDirectoryDTO employee = employeeDirectoryClient.getEmployeeByEmail(normalizeEmail(email));
        if (!employee.isAvailable()) throw new DownstreamServiceException("Identity service is unavailable");
        if (!employee.isActive()) throw new AccessDeniedException("Employee account is disabled");
        return membershipRepository.findByEmployeeEmpIdOrderByProject_Name(employee.getEmpId())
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
            project.setStatus(request.getStatus());
        }
        return toResponse(project);
    }

    @Transactional
    public void archive(Long id) { findProject(id).setStatus(ProjectStatus.ARCHIVED); }

    @Transactional
    public ProjectMemberResponseDTO addMember(Long projectId, String empId) {
        Project project = findProject(projectId);
        if (project.getStatus() == ProjectStatus.ARCHIVED || project.getStatus() == ProjectStatus.COMPLETED) {
            throw new BusinessRuleViolationException("Cannot add members to a completed or archived project");
        }
        if (membershipRepository.existsByProject_IdAndEmployeeEmpId(projectId, empId)) {
            throw new BusinessRuleViolationException("Employee is already assigned to this project");
        }
        EmployeeDirectoryDTO employee;
        try {
            employee = employeeDirectoryClient.getEmployee(empId);
        } catch (RuntimeException exception) {
            throw new DownstreamServiceException("Identity service is unavailable", exception);
        }
        if (!employee.isAvailable()) {
            throw new DownstreamServiceException("Identity service is unavailable");
        }
        if (!employee.isActive()) {
            throw new BusinessRuleViolationException("Only active employee accounts can join a project");
        }
        ProjectMembership membership = new ProjectMembership();
        membership.setProject(project);
        membership.setEmployeeEmpId(employee.getEmpId());
        membership.setEmployeeName(employee.getName());
        membership.setEmployeeEmail(normalizeEmail(employee.getEmail()));
        return toMemberResponse(membershipRepository.save(membership));
    }

    public List<ProjectMemberResponseDTO> getMembers(Long projectId) {
        findProject(projectId);
        return membershipRepository.findByProject_IdOrderByEmployeeName(projectId)
                .stream().map(this::toMemberResponse).toList();
    }

    public ProjectTaskEligibilityDTO taskEligibility(Long projectId, String empId) {
        Project project = findProject(projectId);
        boolean eligible = project.getStatus() != ProjectStatus.ARCHIVED
                && project.getStatus() != ProjectStatus.COMPLETED
                && membershipRepository.existsByProject_IdAndEmployeeEmpId(projectId, empId);
        return new ProjectTaskEligibilityDTO(true, eligible, project.getId(), project.getCode(), project.getName());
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
        dto.setMembers(membershipRepository.findByProject_IdOrderByEmployeeName(project.getId())
                .stream().map(this::toMemberResponse).toList());
        return dto;
    }

    private ProjectMemberResponseDTO toMemberResponse(ProjectMembership membership) {
        ProjectMemberResponseDTO dto = new ProjectMemberResponseDTO();
        dto.setEmpId(membership.getEmployeeEmpId());
        dto.setName(membership.getEmployeeName());
        dto.setEmail(membership.getEmployeeEmail());
        dto.setAssignedAt(membership.getAssignedAt());
        return dto;
    }
}
