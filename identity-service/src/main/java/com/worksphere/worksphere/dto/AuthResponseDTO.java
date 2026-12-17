package com.worksphere.worksphere.dto;

import java.time.Instant;
import java.util.List;

public class AuthResponseDTO {
    private final String accessToken;
    private final String tokenType = "Bearer";
    private final Instant expiresAt;
    private final String email;
    private final List<String> authorities;

    public AuthResponseDTO(String accessToken, Instant expiresAt, String email, List<String> authorities) {
        this.accessToken = accessToken;
        this.expiresAt = expiresAt;
        this.email = email;
        this.authorities = List.copyOf(authorities);
    }

    public String getAccessToken() { return accessToken; }
    public String getTokenType() { return tokenType; }
    public Instant getExpiresAt() { return expiresAt; }
    public String getEmail() { return email; }
    public List<String> getAuthorities() { return authorities; }
}
