package com.flitey.flitey_micro_gds.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

/**
 * An individual flight leg inside a journey.
 */
public record SegmentDto(
        @NotNull @Positive Integer segmentOrder,
        @NotBlank @Size(max = 10) String flightNumber,
        @NotBlank @Size(min = 3, max = 3) String origin,
        @NotBlank @Size(min = 3, max = 3) String destination,
        @NotNull Instant departureTime,
        @NotNull Instant arrivalTime,
        @NotBlank @Size(max = 16) String fareClass
) {
}
