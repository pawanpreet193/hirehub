package com.hirehub.security;

import com.hirehub.domain.enums.Role;
import java.util.UUID;

public record SecurityUser(UUID id, String email, Role role, UUID companyId) {
}
