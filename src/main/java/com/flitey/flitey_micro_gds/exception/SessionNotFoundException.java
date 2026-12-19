package com.flitey.flitey_micro_gds.exception;

import java.util.UUID;

public class SessionNotFoundException extends RuntimeException {

    public SessionNotFoundException(UUID sessionId) {
        super("Booking session not found: " + sessionId);
    }
}
