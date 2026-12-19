package com.flitey.flitey_micro_gds.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request to open a new booking session.
 */
public record OpenBookingSessionRequest(
        @NotBlank @Size(min = 3, max = 3) String currency
) {
}
