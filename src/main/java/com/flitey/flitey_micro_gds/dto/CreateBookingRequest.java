package com.flitey.flitey_micro_gds.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Request payload to create a new PNR booking.
 */
public record CreateBookingRequest(
        @NotBlank @Size(min = 3, max = 3) String currency,
        @NotNull @PositiveOrZero BigDecimal totalAmount,
        @NotEmpty @Valid Map<String, JourneyDto> journeys,
        @NotEmpty @Valid Map<String, PassengerDto> passengers
) {
}
