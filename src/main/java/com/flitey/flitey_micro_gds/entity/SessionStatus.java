package com.flitey.flitey_micro_gds.entity;

/**
 * Lifecycle state of a working booking/servicing session.
 */
public enum SessionStatus {
    ACTIVE,
    COMMITTED,
    ABORTED,
    EXPIRED
}
