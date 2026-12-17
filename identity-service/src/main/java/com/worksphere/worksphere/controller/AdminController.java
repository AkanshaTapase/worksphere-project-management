package com.worksphere.worksphere.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.worksphere.worksphere.dto.AdminEmployeeCreateRequestDTO;
import com.worksphere.worksphere.dto.AdminEmployeeOnboardResponseDTO;
import com.worksphere.worksphere.dto.EmployeeRequestDTO;
import com.worksphere.worksphere.dto.EmployeeResponseDTO;
import com.worksphere.worksphere.service.AdminEmployeeService;
import com.worksphere.worksphere.service.EmployeeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/employees")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminEmployeeService adminEmployeeService;
    private final EmployeeService employeeService;

    public AdminController(AdminEmployeeService adminEmployeeService, EmployeeService employeeService) {
        this.adminEmployeeService = adminEmployeeService;
        this.employeeService = employeeService;
    }

    @PostMapping
    public ResponseEntity<AdminEmployeeOnboardResponseDTO> onboardEmployee(
            @Valid @RequestBody AdminEmployeeCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminEmployeeService.onboardEmployee(request));
    }

    @GetMapping
    public ResponseEntity<List<EmployeeResponseDTO>> getEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @GetMapping("/{empId}")
    public ResponseEntity<EmployeeResponseDTO> getEmployee(@PathVariable String empId) {
        return ResponseEntity.ok(employeeService.getEmployeeById(empId));
    }

    @PutMapping("/{empId}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable String empId,
            @Valid @RequestBody EmployeeRequestDTO request) {
        return ResponseEntity.ok(employeeService.updateEmployee(empId, request));
    }

    @DeleteMapping("/{empId}")
    public ResponseEntity<Void> deactivateEmployee(@PathVariable String empId) {
        employeeService.deactivateEmployee(empId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{empId}/reactivate")
    public ResponseEntity<Void> reactivateEmployee(@PathVariable String empId) {
        employeeService.reactivateEmployee(empId);
        return ResponseEntity.noContent().build();
    }
}
