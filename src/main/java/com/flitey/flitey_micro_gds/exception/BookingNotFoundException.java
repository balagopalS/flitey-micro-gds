package com.flitey.flitey_micro_gds.exception;

public class BookingNotFoundException extends RuntimeException {

    public BookingNotFoundException(String pnr) {
        super("Booking not found for PNR: " + pnr);
    }
}
