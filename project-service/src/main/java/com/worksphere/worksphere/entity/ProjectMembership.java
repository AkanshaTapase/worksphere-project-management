package com.worksphere.worksphere.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "project_memberships", uniqueConstraints =
        @UniqueConstraint(name = "uk_project_member", columnNames = {"project_id", "employee_emp_id"}))
public class ProjectMembership {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "employee_emp_id", nullable = false, length = 64)
    private String employeeEmpId;

    @Column(name = "employee_name", nullable = false, length = 100)
    private String employeeName;

    @Column(name = "employee_email", nullable = false, length = 254)
    private String employeeEmail;

    @Column(nullable = false, updatable = false)
    private Instant assignedAt = Instant.now();

    public Long getId() { return id; }
    public Project getProject() { return project; }
    public void setProject(Project project) { this.project = project; }
    public String getEmployeeEmpId() { return employeeEmpId; }
    public void setEmployeeEmpId(String employeeEmpId) { this.employeeEmpId = employeeEmpId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getEmployeeEmail() { return employeeEmail; }
    public void setEmployeeEmail(String employeeEmail) { this.employeeEmail = employeeEmail; }
    public Instant getAssignedAt() { return assignedAt; }
}
