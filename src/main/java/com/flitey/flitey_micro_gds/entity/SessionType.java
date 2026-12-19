package com.flitey.flitey_micro_gds.entity;

/**
 * Distinguishes between creating a brand-new booking vs. servicing an existing PNR.
 */
public enum SessionType {
    NEW_BOOKING,
    MODIFY
}
