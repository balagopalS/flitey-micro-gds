package com.flitey.flitey_micro_gds.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request to open a servicing/modify session for an existing PNR.
 */
public record OpenModifySessionRequest(
        @NotBlank @Size(min = 6, max = 6) String recordLocator
) {
}
