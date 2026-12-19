package com.flitey.flitey_micro_gds.controller;

import com.flitey.flitey_micro_gds.dto.BookingRecord;
import com.flitey.flitey_micro_gds.dto.CreateBookingRequest;
import com.flitey.flitey_micro_gds.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
@Tag(name = "Bookings", description = "PNR reservation creation and retrieval")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new PNR booking")
    public BookingRecord createBooking(@Valid @RequestBody CreateBookingRequest request) {
        return bookingService.createBooking(request);
    }

    @GetMapping("/{pnr}")
    @Operation(summary = "Retrieve a booking by PNR")
    public BookingRecord getBooking(@PathVariable String pnr) {
        return bookingService.getByPnr(pnr);
    }
}
