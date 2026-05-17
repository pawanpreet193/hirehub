package com.hirehub.dto;

import com.hirehub.domain.enums.Role;
import java.util.UUID;

public record UserSummaryDto(UUID id, String email, String fullName, Role role, UUID companyId) {
}
