package com.flitey.flitey_micro_gds.service;

import com.flitey.flitey_micro_gds.dto.BookingRecord;
import com.flitey.flitey_micro_gds.dto.BookingSessionDto;
import com.flitey.flitey_micro_gds.dto.CommitSessionRequest;
import com.flitey.flitey_micro_gds.dto.JourneyDto;
import com.flitey.flitey_micro_gds.dto.OpenBookingSessionRequest;
import com.flitey.flitey_micro_gds.dto.OpenModifySessionRequest;
import com.flitey.flitey_micro_gds.dto.PassengerDto;
import com.flitey.flitey_micro_gds.dto.UpsertJourneyRequest;
import com.flitey.flitey_micro_gds.entity.BookingEntity;
import com.flitey.flitey_micro_gds.entity.BookingSessionEntity;
import com.flitey.flitey_micro_gds.entity.BookingStatus;
import com.flitey.flitey_micro_gds.entity.SessionStatus;
import com.flitey.flitey_micro_gds.entity.SessionType;
import com.flitey.flitey_micro_gds.exception.BookingConflictException;
import com.flitey.flitey_micro_gds.exception.BookingNotFoundException;
import com.flitey.flitey_micro_gds.exception.InvalidSessionStateException;
import com.flitey.flitey_micro_gds.exception.SessionNotFoundException;
import com.flitey.flitey_micro_gds.repository.BookingRepository;
import com.flitey.flitey_micro_gds.repository.BookingSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingSessionService {

    private static final Duration SESSION_TTL = Duration.ofMinutes(30);

    private final BookingSessionRepository sessionRepository;
    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final PnrGenerator pnrGenerator;
    private final ObjectMapper objectMapper;

    @Transactional
    public BookingSessionDto openNewBookingSession(OpenBookingSessionRequest request) {
        String currency = request.currency().toUpperCase(Locale.ROOT);
        BookingRecord emptyDraft = new BookingRecord(
                null,
                BookingStatus.DRAFT,
                currency,
                BigDecimal.ZERO,
                null,
                null,
                new LinkedHashMap<>(),
                new LinkedHashMap<>()
        );

        BookingSessionEntity session = new BookingSessionEntity();
        session.setSessionType(SessionType.NEW_BOOKING);
        session.setStatus(SessionStatus.ACTIVE);
        session.setCurrency(currency);
        session.setOriginalTotal(BigDecimal.ZERO);
        session.setWorkingTotal(BigDecimal.ZERO);
        session.setAdjustmentAmount(BigDecimal.ZERO);
        session.setWorkingState(toJson(emptyDraft));
        session.setExpiresAt(Instant.now().plus(SESSION_TTL));

        return toDto(sessionRepository.save(session), emptyDraft);
    }

    @Transactional
    public BookingSessionDto openModifySession(OpenModifySessionRequest request) {
        String pnr = request.recordLocator().toUpperCase(Locale.ROOT);
        BookingEntity booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new BookingNotFoundException(pnr));

        BookingRecord snapshot = bookingMapper.toRecord(booking);

        BookingSessionEntity session = new BookingSessionEntity();
        session.setSessionType(SessionType.MODIFY);
        session.setStatus(SessionStatus.ACTIVE);
        session.setTargetPnr(pnr);
        session.setBaseVersion(booking.getVersion());
        session.setCurrency(booking.getCurrency());
        session.setOriginalTotal(booking.getTotalAmount());
        session.setWorkingTotal(booking.getTotalAmount());
        session.setAdjustmentAmount(BigDecimal.ZERO);
        session.setWorkingState(toJson(snapshot));
        session.setExpiresAt(Instant.now().plus(SESSION_TTL));

        return toDto(sessionRepository.save(session), snapshot);
    }

    @Transactional(readOnly = true)
    public BookingSessionDto getSession(UUID sessionId) {
        BookingSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId));
        return toDto(session, fromJson(session.getWorkingState()));
    }

    @Transactional
    public BookingSessionDto upsertJourney(UUID sessionId, UpsertJourneyRequest request) {
        BookingSessionEntity session = requireActiveSession(sessionId);
        BookingRecord current = fromJson(session.getWorkingState());

        Map<String, JourneyDto> journeys = new LinkedHashMap<>(current.journeys());
        journeys.put(request.journey().journeyKey(), request.journey());

        BigDecimal newWorkingTotal = request.newWorkingTotal();
        BookingRecord updated = new BookingRecord(
                current.pnr(),
                current.status(),
                current.currency(),
                newWorkingTotal,
                current.createdAt(),
                current.updatedAt(),
                journeys,
                current.passengers()
        );

        session.setWorkingTotal(newWorkingTotal);
        session.setAdjustmentAmount(newWorkingTotal.subtract(session.getOriginalTotal()));
        session.setWorkingState(toJson(updated));

        return toDto(sessionRepository.save(session), updated);
    }

    @Transactional
    public BookingSessionDto removeJourney(UUID sessionId, String journeyKey, BigDecimal newWorkingTotal) {
        BookingSessionEntity session = requireActiveSession(sessionId);
        BookingRecord current = fromJson(session.getWorkingState());

        Map<String, JourneyDto> journeys = new LinkedHashMap<>(current.journeys());
        journeys.remove(journeyKey);

        BookingRecord updated = new BookingRecord(
                current.pnr(),
                current.status(),
                current.currency(),
                newWorkingTotal,
                current.createdAt(),
                current.updatedAt(),
                journeys,
                current.passengers()
        );

        session.setWorkingTotal(newWorkingTotal);
        session.setAdjustmentAmount(newWorkingTotal.subtract(session.getOriginalTotal()));
        session.setWorkingState(toJson(updated));

        return toDto(sessionRepository.save(session), updated);
    }

    @Transactional
    public BookingSessionDto upsertPassenger(UUID sessionId, PassengerDto passenger) {
        BookingSessionEntity session = requireActiveSession(sessionId);
        BookingRecord current = fromJson(session.getWorkingState());

        Map<String, PassengerDto> passengers = new LinkedHashMap<>(current.passengers());
        passengers.put(passenger.passengerKey(), passenger);

        BookingRecord updated = new BookingRecord(
                current.pnr(),
                current.status(),
                current.currency(),
                current.totalAmount(),
                current.createdAt(),
                current.updatedAt(),
                current.journeys(),
                passengers
        );

        session.setWorkingState(toJson(updated));
        return toDto(sessionRepository.save(session), updated);
    }

    @Transactional
    public BookingSessionDto commitSession(UUID sessionId, CommitSessionRequest request) {
        BookingSessionEntity session = requireActiveSession(sessionId);
        BookingRecord working = fromJson(session.getWorkingState());

        if (working.journeys().isEmpty() || working.passengers().isEmpty()) {
            throw new InvalidSessionStateException("Cannot commit a booking without at least one journey and one passenger.");
        }

        BigDecimal adjustment = session.getAdjustmentAmount();
        if (adjustment.compareTo(BigDecimal.ZERO) > 0 && request.paymentAmount().compareTo(adjustment) < 0) {
            throw new InvalidSessionStateException(
                    "Payment amount " + request.paymentAmount() + " is less than required adjustment " + adjustment);
        }

        BookingEntity savedBooking = (session.getSessionType() == SessionType.NEW_BOOKING)
                ? commitNewBooking(session, working)
                : commitModifyBooking(session, working);

        BookingRecord committedRecord = bookingMapper.toRecord(savedBooking);
        session.setTargetPnr(savedBooking.getPnr());
        session.setStatus(SessionStatus.COMMITTED);
        session.setWorkingState(toJson(committedRecord));

        return toDto(sessionRepository.save(session), committedRecord);
    }

    @Transactional
    public BookingSessionDto abortSession(UUID sessionId) {
        BookingSessionEntity session = requireActiveSession(sessionId);
        session.setStatus(SessionStatus.ABORTED);
        return toDto(sessionRepository.save(session), fromJson(session.getWorkingState()));
    }

    private BookingEntity commitNewBooking(BookingSessionEntity session, BookingRecord working) {
        BookingEntity booking = new BookingEntity();
        booking.setPnr(pnrGenerator.nextUniquePnr());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setCurrency(session.getCurrency());
        booking.setTotalAmount(session.getWorkingTotal());

        working.journeys().forEach((key, j) -> booking.addJourney(bookingMapper.toJourneyEntity(key, j)));
        working.passengers().forEach((key, p) -> booking.addPassenger(bookingMapper.toPassengerEntity(key, p)));

        return bookingRepository.save(booking);
    }

    private BookingEntity commitModifyBooking(BookingSessionEntity session, BookingRecord working) {
        String pnr = session.getTargetPnr();
        BookingEntity booking = bookingRepository.findByPnr(pnr)
                .orElseThrow(() -> new BookingNotFoundException(pnr));

        if (!booking.getVersion().equals(session.getBaseVersion())) {
            throw new BookingConflictException(
                    "Booking " + pnr + " was modified by another session. Please reopen servicing session.");
        }

        booking.setTotalAmount(session.getWorkingTotal());
        booking.getJourneys().clear();
        booking.getPassengers().clear();
        bookingRepository.flush();

        working.journeys().forEach((key, j) -> booking.addJourney(bookingMapper.toJourneyEntity(key, j)));
        working.passengers().forEach((key, p) -> booking.addPassenger(bookingMapper.toPassengerEntity(key, p)));

        return bookingRepository.save(booking);
    }

    private BookingSessionEntity requireActiveSession(UUID sessionId) {
        BookingSessionEntity session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId));
        if (session.getStatus() != SessionStatus.ACTIVE) {
            throw new InvalidSessionStateException("Session is not active: " + session.getStatus());
        }
        if (Instant.now().isAfter(session.getExpiresAt())) {
            session.setStatus(SessionStatus.EXPIRED);
            sessionRepository.save(session);
            throw new InvalidSessionStateException("Session has expired: " + sessionId);
        }
        return session;
    }

    private BookingSessionDto toDto(BookingSessionEntity entity, BookingRecord workingBooking) {
        return new BookingSessionDto(
                entity.getId(),
                entity.getSessionType(),
                entity.getStatus(),
                entity.getTargetPnr(),
                entity.getCurrency(),
                entity.getOriginalTotal(),
                entity.getWorkingTotal(),
                entity.getAdjustmentAmount(),
                workingBooking,
                entity.getExpiresAt()
        );
    }

    private String toJson(BookingRecord record) {
        return objectMapper.writeValueAsString(record);
    }

    private BookingRecord fromJson(String json) {
        return objectMapper.readValue(json, BookingRecord.class);
    }
}
