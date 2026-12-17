package com.worksphere.worksphere.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.worksphere.worksphere.dto.EmployeeProfileUpdateRequestDTO;
import com.worksphere.worksphere.dto.EmployeeResponseDTO;
import com.worksphere.worksphere.service.EmployeeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employees/me")
@PreAuthorize("hasRole('EMPLOYEE')")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public ResponseEntity<EmployeeResponseDTO> getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(employeeService.getMyProfile(jwt.getSubject()));
    }

    @PatchMapping
    public ResponseEntity<EmployeeResponseDTO> updateMyProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody EmployeeProfileUpdateRequestDTO request) {
        return ResponseEntity.ok(employeeService.updateMyProfile(jwt.getSubject(), request));
    }
}
