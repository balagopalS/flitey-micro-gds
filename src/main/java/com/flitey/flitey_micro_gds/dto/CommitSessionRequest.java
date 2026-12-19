package com.flitey.flitey_micro_gds.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Commits the active session with payment (or settlement for zero/refund adjustments).
 */
public record CommitSessionRequest(
        @NotNull @PositiveOrZero BigDecimal paymentAmount,
        @NotBlank String paymentMethod
) {
}
