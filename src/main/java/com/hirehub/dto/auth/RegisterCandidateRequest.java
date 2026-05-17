package com.hirehub.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterCandidateRequest(
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @Size(min = 8, message = "Password must be at least 8 characters") String password,
        @NotBlank String confirmPassword,
        @Pattern(regexp = "^[+0-9()\\-\\s]{7,30}$", message = "Enter a valid phone number") String phone) {
}
