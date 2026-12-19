package com.flitey.flitey_micro_gds.repository;

import com.flitey.flitey_micro_gds.entity.BookingSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BookingSessionRepository extends JpaRepository<BookingSessionEntity, UUID> {
}
