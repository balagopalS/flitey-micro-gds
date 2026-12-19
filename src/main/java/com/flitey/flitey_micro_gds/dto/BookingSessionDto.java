package com.flitey.flitey_micro_gds.dto;

import com.flitey.flitey_micro_gds.entity.SessionStatus;
import com.flitey.flitey_micro_gds.entity.SessionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Current state of a booking or servicing session, including price adjustments.
 */
public record BookingSessionDto(
        UUID sessionId,
        SessionType sessionType,
        SessionStatus status,
        String recordLocator,
        String currency,
        BigDecimal originalTotal,
        BigDecimal workingTotal,
        BigDecimal adjustmentAmount,
        BookingRecord workingBooking,
        Instant expiresAt
) {
}
