
package com.worksphere.worksphere.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

import com.worksphere.worksphere.dto.AdminEmployeeCreateRequestDTO;
import com.worksphere.worksphere.dto.AdminEmployeeOnboardResponseDTO;
import com.worksphere.worksphere.dto.EmployeeResponseDTO;

import com.worksphere.worksphere.entity.AppUser;
import com.worksphere.worksphere.entity.Employee;
import com.worksphere.worksphere.entity.EmployeeInvitation;
import com.worksphere.worksphere.entity.Role;

import com.worksphere.worksphere.exception.DuplicateEmployeeIdException;
import com.worksphere.worksphere.exception.EmailAlreadyExistsException;

import com.worksphere.worksphere.repository.AppUserRepository;
import com.worksphere.worksphere.repository.EmployeeInvitationRepository;
import com.worksphere.worksphere.repository.EmployeeRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminEmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AppUserRepository appUserRepository;
    private final EmployeeInvitationRepository invitationRepository;
    private final InvitationTokenService invitationTokenService;

    @Value("${app.security.invitation.activation-url:http://localhost:3000/activate}")
    private String activationUrl;

    public AdminEmployeeService(
            EmployeeRepository employeeRepository,
            AppUserRepository appUserRepository,
            EmployeeInvitationRepository invitationRepository,
            InvitationTokenService invitationTokenService) {

        this.employeeRepository = employeeRepository;
        this.appUserRepository = appUserRepository;
        this.invitationRepository = invitationRepository;
        this.invitationTokenService = invitationTokenService;
    }

    @Transactional
    public AdminEmployeeOnboardResponseDTO onboardEmployee(
            AdminEmployeeCreateRequestDTO request) {

        // 1. Normalize input
        String empId = request.getEmpId().trim();
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        // 2. Check duplicate employee ID
        if (employeeRepository.existsByEmpId(empId)) {
            throw new DuplicateEmployeeIdException(
                    "Employee ID already exists: " + empId);
        }

        // 3. Check duplicate email
        if (employeeRepository.existsByEmail(email)
                || appUserRepository.existsByEmail(email)) {

            throw new EmailAlreadyExistsException(
                    "Email already registered: " + email);
        }

        // 4. Create employee login account
        AppUser user = new AppUser();

        user.setEmail(email);
        user.setPasswordHash(null);
        user.setRole(Role.EMPLOYEE);
        user.setEnabled(false);

        AppUser savedUser = appUserRepository.save(user);

        // 5. Create employee profile
        Employee employee = new Employee();

        employee.setEmpId(empId);
        employee.setName(request.getName().trim());
        employee.setEmail(email);
        employee.setDepartment(request.getDepartment().trim());
        employee.setDesignation(request.getDesignation().trim());
        employee.setUser(savedUser);

        Employee savedEmployee = employeeRepository.save(employee);

        // 6. Generate secure invitation token
        String rawToken = invitationTokenService.generateToken();

        // 7. Store only the token hash
        EmployeeInvitation invitation = new EmployeeInvitation();

        Instant now = Instant.now();

        invitation.setUser(savedUser);
        invitation.setTokenHash(
                invitationTokenService.hashToken(rawToken));
        invitation.setCreatedAt(now);
        invitation.setExpiresAt(now.plus(Duration.ofHours(24)));
        invitation.setUsedAt(null);

        invitationRepository.save(invitation);

        // 8. Prepare safe employee response
        EmployeeResponseDTO employeeResponse =
                new EmployeeResponseDTO();

        employeeResponse.setId(savedEmployee.getId());
        employeeResponse.setEmpId(savedEmployee.getEmpId());
        employeeResponse.setName(savedEmployee.getName());
        employeeResponse.setEmail(savedEmployee.getEmail());
        employeeResponse.setDepartment(savedEmployee.getDepartment());
        employeeResponse.setDesignation(savedEmployee.getDesignation());

        // 9. Build one-time activation link
        String link = activationUrl + "?token=" + rawToken;

        // 10. Return employee details and activation link
        AdminEmployeeOnboardResponseDTO response =
                new AdminEmployeeOnboardResponseDTO();

        response.setEmployee(employeeResponse);
        response.setActivationLink(link);
        response.setExpiresAt(invitation.getExpiresAt());

        return response;
    }
}
