package com.worksphere.worksphere.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.worksphere.worksphere.dto.EmployeeDirectoryDTO;
import com.worksphere.worksphere.dto.EmployeeResponseDTO;
import com.worksphere.worksphere.service.EmployeeService;

@RestController
@RequestMapping("/internal/employees")
@PreAuthorize("hasRole('ADMIN')")
public class IdentityInternalController {
    private final EmployeeService employeeService;

    public IdentityInternalController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/{empId}")
    public ResponseEntity<EmployeeDirectoryDTO> getEmployee(@PathVariable String empId) {
        EmployeeResponseDTO employee = employeeService.getEmployeeById(empId);
        return ResponseEntity.ok(toDirectoryResponse(employee));
    }

    @GetMapping("/by-email/{email}")
    public ResponseEntity<EmployeeDirectoryDTO> getEmployeeByEmail(@PathVariable String email) {
        EmployeeResponseDTO employee = employeeService.getDirectoryProfile(email);
        return ResponseEntity.ok(toDirectoryResponse(employee));
    }

    private EmployeeDirectoryDTO toDirectoryResponse(EmployeeResponseDTO employee) {
        EmployeeDirectoryDTO response = new EmployeeDirectoryDTO();
        response.setEmpId(employee.getEmpId());
        response.setName(employee.getName());
        response.setEmail(employee.getEmail());
        response.setActive(employee.isActive());
        response.setAvailable(true);
        return response;
    }
}
