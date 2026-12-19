package com.flitey.flitey_micro_gds.dto;

import com.flitey.flitey_micro_gds.entity.PassengerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Passenger details keyed by {@code passengerKey}.
 */
public record PassengerDto(
        @NotBlank String passengerKey,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotNull PassengerType passengerType
) {
}
