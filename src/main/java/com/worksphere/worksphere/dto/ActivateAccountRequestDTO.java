package com.worksphere.worksphere.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ActivateAccountRequestDTO {
    @NotBlank
    private String token;

    @NotBlank
    @Size(min = 12, max = 128, message = "Password must be between 12 and 128 characters")
    private String password;

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
