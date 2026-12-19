package com.flitey.flitey_micro_gds.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Adds or replaces a journey in the active session and updates the working total.
 */
public record UpsertJourneyRequest(
        @NotNull @Valid JourneyDto journey,
        @NotNull @PositiveOrZero BigDecimal newWorkingTotal
) {
}
