package com.worksphere.worksphere.service;

import java.time.Instant;
import java.util.Locale;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.worksphere.worksphere.dto.AuthResponseDTO;
import com.worksphere.worksphere.dto.LoginRequestDTO;
import com.worksphere.worksphere.entity.EmployeeInvitation;
import com.worksphere.worksphere.exception.InvalidInvitationException;
import com.worksphere.worksphere.repository.EmployeeInvitationRepository;

@Service
public class AuthenticationService {
    private static final long TOKEN_LIFETIME_SECONDS = 3600;

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final EmployeeInvitationRepository invitationRepository;
    private final InvitationTokenService invitationTokenService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.security.jwt.issuer:worksphere}")
    private String issuer;

    public AuthenticationService(AuthenticationManager authenticationManager,
            JwtEncoder jwtEncoder,
            EmployeeInvitationRepository invitationRepository,
            InvitationTokenService invitationTokenService,
            PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
        this.invitationRepository = invitationRepository;
        this.invitationTokenService = invitationTokenService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponseDTO login(LoginRequestDTO request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, request.getPassword()));
        UserDetails user = (UserDetails) authentication.getPrincipal();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(TOKEN_LIFETIME_SECONDS);
        List<String> authorities = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(user.getUsername())
                .claim("authorities", authorities)
                .build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new AuthResponseDTO(token, expiresAt, user.getUsername(), authorities);
    }

    @Transactional
    public void activate(String rawToken, String newPassword) {
        String tokenHash = invitationTokenService.hashToken(rawToken);
        EmployeeInvitation invitation = invitationRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new InvalidInvitationException("Invitation is invalid or has expired"));
        Instant now = Instant.now();
        if (invitation.getUsedAt() != null || !invitation.getExpiresAt().isAfter(now)) {
            throw new InvalidInvitationException("Invitation is invalid or has expired");
        }

        var user = invitation.getUser();
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setEnabled(true);
        invitation.setUsedAt(now);
    }
}
