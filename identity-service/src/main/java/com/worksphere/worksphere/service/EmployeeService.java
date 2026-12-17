package com.worksphere.worksphere.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.worksphere.worksphere.dto.EmployeeProfileUpdateRequestDTO;
import com.worksphere.worksphere.dto.EmployeeRequestDTO;
import com.worksphere.worksphere.dto.EmployeeResponseDTO;
import com.worksphere.worksphere.entity.Employee;
import com.worksphere.worksphere.exception.DuplicateEmployeeIdException;
import com.worksphere.worksphere.exception.EmailAlreadyExistsException;
import com.worksphere.worksphere.exception.ResourceNotFoundException;
import com.worksphere.worksphere.repository.AppUserRepository;
import com.worksphere.worksphere.repository.EmployeeRepository;

@Service
@Transactional(readOnly = true)
public class EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final AppUserRepository appUserRepository;

    public EmployeeService(EmployeeRepository employeeRepository, AppUserRepository appUserRepository) {
        this.employeeRepository = employeeRepository;
        this.appUserRepository = appUserRepository;
    }

    public List<EmployeeResponseDTO> getAllEmployees() {
        return employeeRepository.findAll().stream().map(this::convertToDTO).toList();
    }

    public EmployeeResponseDTO getEmployeeById(String empId) {
        return convertToDTO(findEmployee(empId));
    }

    public EmployeeResponseDTO getMyProfile(String email) {
        Employee employee = employeeRepository.findByUser_Email(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"));
        ensureActiveAccount(employee);
        return convertToDTO(employee);
    }

    public EmployeeResponseDTO getDirectoryProfile(String email) {
        Employee employee = employeeRepository.findByUser_Email(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"));
        return convertToDTO(employee);
    }

    @Transactional
    public EmployeeResponseDTO updateMyProfile(String email, EmployeeProfileUpdateRequestDTO request) {
        Employee employee = employeeRepository.findByUser_Email(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"));
        ensureActiveAccount(employee);
        employee.setName(request.getName().trim());
        return convertToDTO(employee);
    }

    @Transactional
    public EmployeeResponseDTO updateEmployee(String empId, EmployeeRequestDTO request) {
        Employee employee = findEmployee(empId);
        String email = normalizeEmail(request.getEmail());
        String requestedEmpId = request.getEmpId().trim();
        if (!employee.getEmpId().equals(requestedEmpId)
                && employeeRepository.existsByEmpId(requestedEmpId)) {
            throw new DuplicateEmployeeIdException("Employee ID already exists: " + requestedEmpId);
        }
        if (!employee.getEmail().equalsIgnoreCase(email)) {
            boolean userEmailTaken = employee.getUser() == null
                    ? appUserRepository.existsByEmail(email)
                    : appUserRepository.existsByEmailAndIdNot(email, employee.getUser().getId());
            if (employeeRepository.existsByEmailAndIdNot(email, employee.getId()) || userEmailTaken) {
                throw new EmailAlreadyExistsException("Email already registered: " + email);
            }
        }

        employee.setName(request.getName().trim());
        employee.setEmpId(requestedEmpId);
        employee.setEmail(email);
        employee.setDepartment(request.getDepartment().trim());
        employee.setDesignation(request.getDesignation().trim());
        if (employee.getUser() != null) {
            employee.getUser().setEmail(email);
        }
        return convertToDTO(employee);
    }

    @Transactional
    public void deactivateEmployee(String empId) {
        Employee employee = findEmployee(empId);
        if (employee.getUser() != null) {
            employee.getUser().setEnabled(false);
        }
    }

    @Transactional
    public void reactivateEmployee(String empId) {
        Employee employee = findEmployee(empId);
        if (employee.getUser() != null) {
            employee.getUser().setEnabled(true);
        }
    }

    private Employee findEmployee(String empId) {
        return employeeRepository.findByEmpId(empId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with emp_id: " + empId));
    }

    private EmployeeResponseDTO convertToDTO(Employee employee) {
        EmployeeResponseDTO dto = new EmployeeResponseDTO();
        dto.setId(employee.getId());
        dto.setEmpId(employee.getEmpId());
        dto.setName(employee.getName());
        dto.setEmail(employee.getEmail());
        dto.setDepartment(employee.getDepartment());
        dto.setDesignation(employee.getDesignation());
        dto.setActive(employee.getUser() != null && employee.getUser().isEnabled());
        return dto;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void ensureActiveAccount(Employee employee) {
        if (employee.getUser() == null || !employee.getUser().isEnabled()) {
            throw new AccessDeniedException("Employee account is disabled");
        }
    }
}
