package com.hirehub.dto.offer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateOfferRequest(
        @NotNull UUID applicationId,
        @NotBlank String designation,
        @NotBlank String department,
        @NotNull LocalDate joiningDate,
        @NotNull BigDecimal baseSalary,
        BigDecimal bonus,
        String equity,
        String benefits,
        String customMessage) {
}
