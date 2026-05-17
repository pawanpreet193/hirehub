package com.hirehub.dto.auth;

import com.hirehub.domain.enums.Role;
import java.time.Duration;
import java.util.UUID;

public record AuthResult(UUID userId, String email, Role role, UUID companyId, String token, Duration maxAge) {

    public String landingPath() {
        return switch (role) {
            case HR_MANAGER -> "/hr/dashboard";
            case RECRUITER -> "/recruiter/dashboard";
            case HIRING_MANAGER -> "/hiring-manager/dashboard";
            case INTERVIEWER -> "/interviewer/dashboard";
            case CANDIDATE -> "/candidate/dashboard";
        };
    }
}
