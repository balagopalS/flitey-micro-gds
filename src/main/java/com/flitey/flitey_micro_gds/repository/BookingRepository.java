package com.flitey.flitey_micro_gds.repository;

import com.flitey.flitey_micro_gds.entity.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<BookingEntity, Long> {

    Optional<BookingEntity> findByPnr(String pnr);

    boolean existsByPnr(String pnr);
}
