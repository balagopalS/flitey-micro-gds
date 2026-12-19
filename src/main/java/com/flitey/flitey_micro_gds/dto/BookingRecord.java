package com.flitey.flitey_micro_gds.dto;

import com.flitey.flitey_micro_gds.entity.BookingStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

/**
 * Top-level PNR reservation record DTO returned by the API.
 */
public record BookingRecord(
        String pnr,
        BookingStatus status,
        String currency,
        BigDecimal totalAmount,
        Instant createdAt,
        Instant updatedAt,
        Map<String, JourneyDto> journeys,
        Map<String, PassengerDto> passengers
) {
}
