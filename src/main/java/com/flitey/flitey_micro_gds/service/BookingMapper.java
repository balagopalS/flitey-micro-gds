package com.flitey.flitey_micro_gds.service;

import com.flitey.flitey_micro_gds.dto.BookingRecord;
import com.flitey.flitey_micro_gds.dto.JourneyDto;
import com.flitey.flitey_micro_gds.dto.PassengerDto;
import com.flitey.flitey_micro_gds.dto.SegmentDto;
import com.flitey.flitey_micro_gds.entity.BookingEntity;
import com.flitey.flitey_micro_gds.entity.JourneyEntity;
import com.flitey.flitey_micro_gds.entity.PassengerEntity;
import com.flitey.flitey_micro_gds.entity.SegmentEntity;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Maps between relational JPA entities and {@link BookingRecord} API DTOs.
 */
@Component
public class BookingMapper {

    public BookingRecord toRecord(BookingEntity entity) {
        Map<String, JourneyDto> journeys = new LinkedHashMap<>();
        for (JourneyEntity j : entity.getJourneys()) {
            journeys.put(j.getJourneyKey(), toJourneyDto(j));
        }

        Map<String, PassengerDto> passengers = new LinkedHashMap<>();
        for (PassengerEntity p : entity.getPassengers()) {
            passengers.put(p.getPassengerKey(), toPassengerDto(p));
        }

        return new BookingRecord(
                entity.getPnr(),
                entity.getStatus(),
                entity.getCurrency(),
                entity.getTotalAmount(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                journeys,
                passengers
        );
    }

    private JourneyDto toJourneyDto(JourneyEntity entity) {
        List<SegmentDto> segments = entity.getSegments().stream()
                .map(this::toSegmentDto)
                .toList();
        return new JourneyDto(
                entity.getJourneyKey(),
                entity.getOrigin(),
                entity.getDestination(),
                segments
        );
    }

    private SegmentDto toSegmentDto(SegmentEntity entity) {
        return new SegmentDto(
                entity.getSegmentOrder(),
                entity.getFlightNumber(),
                entity.getOrigin(),
                entity.getDestination(),
                entity.getDepartureTime(),
                entity.getArrivalTime(),
                entity.getFareClass()
        );
    }

    private PassengerDto toPassengerDto(PassengerEntity entity) {
        return new PassengerDto(
                entity.getPassengerKey(),
                entity.getFirstName(),
                entity.getLastName(),
                entity.getPassengerType()
        );
    }

    public JourneyEntity toJourneyEntity(String mapKey, JourneyDto dto) {
        JourneyEntity journey = new JourneyEntity();
        journey.setJourneyKey(mapKey);
        journey.setOrigin(dto.origin().toUpperCase(Locale.ROOT));
        journey.setDestination(dto.destination().toUpperCase(Locale.ROOT));
        for (SegmentDto segDto : dto.segments()) {
            SegmentEntity seg = new SegmentEntity();
            seg.setSegmentOrder(segDto.segmentOrder());
            seg.setFlightNumber(segDto.flightNumber().toUpperCase(Locale.ROOT));
            seg.setOrigin(segDto.origin().toUpperCase(Locale.ROOT));
            seg.setDestination(segDto.destination().toUpperCase(Locale.ROOT));
            seg.setDepartureTime(segDto.departureTime());
            seg.setArrivalTime(segDto.arrivalTime());
            seg.setFareClass(segDto.fareClass().toUpperCase(Locale.ROOT));
            journey.addSegment(seg);
        }
        return journey;
    }

    public PassengerEntity toPassengerEntity(String mapKey, PassengerDto dto) {
        PassengerEntity pax = new PassengerEntity();
        pax.setPassengerKey(mapKey);
        pax.setFirstName(dto.firstName());
        pax.setLastName(dto.lastName());
        pax.setPassengerType(dto.passengerType());
        return pax;
    }
}
