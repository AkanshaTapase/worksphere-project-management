
package com.worksphere.worksphere.dto;

import java.time.Instant;

public class AdminEmployeeOnboardResponseDTO {

    private EmployeeResponseDTO employee;
    private String activationLink;
    private Instant expiresAt;

    public EmployeeResponseDTO getEmployee() {
        return employee;
    }

    public void setEmployee(EmployeeResponseDTO employee) {
        this.employee = employee;
    }

    public String getActivationLink() {
        return activationLink;
    }

    public void setActivationLink(String activationLink) {
        this.activationLink = activationLink;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }
}
