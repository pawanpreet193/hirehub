package com.hirehub.service.impl;

import com.hirehub.domain.entity.User;
import com.hirehub.domain.enums.Role;
import com.hirehub.dto.auth.AuthResult;
import com.hirehub.dto.auth.LoginRequest;
import com.hirehub.dto.auth.RegisterCandidateRequest;
import com.hirehub.dto.auth.ResetPasswordRequest;
import com.hirehub.exception.ResourceNotFoundException;
import com.hirehub.repository.UserRepository;
import com.hirehub.security.JwtUtil;
import com.hirehub.service.AuthService;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${app.redis.session-prefix}")
    private String sessionPrefix;

    @Override
    public AuthResult login(LoginRequest request) {
        String email = normalize(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String token = jwtUtil.generateToken(user);
        Duration ttl = request.rememberMe() ? Duration.ofDays(14) : Duration.ofHours(24);
        redisTemplate.opsForValue().set(sessionKey(token), user.getId().toString(), ttl);
        return new AuthResult(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getCompany() == null ? null : user.getCompany().getId(),
                token,
                ttl);
    }

    @Override
    public void logout(String token) {
        if (token != null && !token.isBlank()) {
            redisTemplate.delete(sessionKey(token));
        }
    }

    @Override
    @Transactional
    public void registerCandidate(RegisterCandidateRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        String email = normalize(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account already exists with this email");
        }
        userRepository.save(User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName().trim())
                .phone(request.phone())
                .role(Role.CANDIDATE)
                .active(true)
                .build());
    }

    @Override
    public void initiatePasswordReset(String email) {
        userRepository.findByEmailIgnoreCase(normalize(email)).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            redisTemplate.opsForValue().set(resetKey(token), user.getId().toString(), Duration.ofMinutes(30));
            // Phase 4 wires this to SES email templates; for Phase 1 the token is persisted for handoff.
        });
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        if (!request.password().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        Object userId = redisTemplate.opsForValue().get(resetKey(request.token()));
        if (userId == null) {
            throw new IllegalArgumentException("Password reset token is invalid or expired");
        }
        User user = userRepository.findById(UUID.fromString(userId.toString()))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        userRepository.save(user);
        redisTemplate.delete(resetKey(request.token()));
    }

    private String sessionKey(String token) {
        return sessionPrefix + ":" + token;
    }

    private String resetKey(String token) {
        return "hirehub:password-reset:" + token;
    }

    private String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
