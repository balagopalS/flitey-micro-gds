package com.flitey.flitey_micro_gds.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * A directional journey (e.g., outbound or return) keyed by {@code journeyKey}.
 */
public record JourneyDto(
        @NotBlank String journeyKey,
        @NotBlank @Size(min = 3, max = 3) String origin,
        @NotBlank @Size(min = 3, max = 3) String destination,
        @NotEmpty @Valid List<SegmentDto> segments
) {
}
