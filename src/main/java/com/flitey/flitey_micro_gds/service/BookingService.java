package com.flitey.flitey_micro_gds.service;

import com.flitey.flitey_micro_gds.dto.BookingRecord;
import com.flitey.flitey_micro_gds.dto.CreateBookingRequest;
import com.flitey.flitey_micro_gds.entity.BookingEntity;
import com.flitey.flitey_micro_gds.entity.BookingStatus;
import com.flitey.flitey_micro_gds.exception.BookingNotFoundException;
import com.flitey.flitey_micro_gds.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final PnrGenerator pnrGenerator;

    @Transactional
    public BookingRecord createBooking(CreateBookingRequest request) {
        BookingEntity booking = new BookingEntity();
        booking.setPnr(pnrGenerator.nextUniquePnr());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setCurrency(request.currency().toUpperCase(Locale.ROOT));
        booking.setTotalAmount(request.totalAmount());

        request.journeys().forEach((key, journeyDto) ->
                booking.addJourney(bookingMapper.toJourneyEntity(key, journeyDto)));
        request.passengers().forEach((key, paxDto) ->
                booking.addPassenger(bookingMapper.toPassengerEntity(key, paxDto)));

        BookingEntity saved = bookingRepository.save(booking);
        return bookingMapper.toRecord(saved);
    }

    @Transactional(readOnly = true)
    public BookingRecord getByPnr(String pnr) {
        String normalizedPnr = pnr.toUpperCase(Locale.ROOT);
        BookingEntity booking = bookingRepository.findByPnr(normalizedPnr)
                .orElseThrow(() -> new BookingNotFoundException(normalizedPnr));
        return bookingMapper.toRecord(booking);
    }
}
