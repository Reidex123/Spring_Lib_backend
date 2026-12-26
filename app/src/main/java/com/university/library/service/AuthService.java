package com.university.library.service;

import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.Role;
import com.university.library.dto.AuthDtos.AuthResponse;
import com.university.library.dto.AuthDtos.LoginRequest;
import com.university.library.dto.AuthDtos.RegisterRequest;
import com.university.library.dto.AuthDtos.UserProfileDto;
import com.university.library.exception.ConflictException;
import com.university.library.exception.ResourceNotFoundException;
import com.university.library.repository.UserRepository;
import com.university.library.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            AuditService auditService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
            );
        } catch (AuthenticationException ex) {
            auditService.record(normalizedEmail, "AUTH_LOGIN", "auth", "FAILURE",
                    "Authentication rejected: " + ex.getClass().getSimpleName());
            throw ex;
        }

        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        String token = jwtService.generateToken(user);
        auditService.record(user.getEmail(), "AUTH_LOGIN", "user:" + user.getId(), "SUCCESS",
                "Issued JWT for role " + user.getRole());

        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), toProfile(user));
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this university email already exists.");
        }

        // Always assign STUDENT and ACTIVE to prevent mass-assignment privilege escalation
        User user = new User(
                request.fullName().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.password()),
                Role.STUDENT,
                AccountStatus.ACTIVE
        );
        user = userRepository.save(user);

        String token = jwtService.generateToken(user);
        auditService.record(user.getEmail(), "AUTH_REGISTER", "user:" + user.getId(), "SUCCESS",
                "Self-registered student account");

        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), toProfile(user));
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found."));
        return toProfile(user);
    }

    @Transactional
    public String requestPasswordReset(String email) {
        String normalizedEmail = email.trim().toLowerCase();
        // Always return the same message regardless of whether the email exists (anti-enumeration)
        auditService.record(normalizedEmail, "AUTH_PASSWORD_RESET", "auth", "ACCEPTED",
                "Password reset request accepted (simulated delivery)");
        return "If an account matches that university email, password reset instructions have been sent.";
    }

    @Transactional
    public void recordLogout(String email) {
        auditService.record(email, "AUTH_LOGOUT", "auth", "SUCCESS", "User signed out");
    }

    public static UserProfileDto toProfile(User user) {
        return new UserProfileDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
