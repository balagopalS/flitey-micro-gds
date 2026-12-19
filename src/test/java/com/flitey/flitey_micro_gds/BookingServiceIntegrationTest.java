package com.flitey.flitey_micro_gds;

import com.flitey.flitey_micro_gds.dto.BookingRecord;
import com.flitey.flitey_micro_gds.dto.CreateBookingRequest;
import com.flitey.flitey_micro_gds.dto.JourneyDto;
import com.flitey.flitey_micro_gds.dto.PassengerDto;
import com.flitey.flitey_micro_gds.dto.SegmentDto;
import com.flitey.flitey_micro_gds.entity.BookingStatus;
import com.flitey.flitey_micro_gds.entity.PassengerType;
import com.flitey.flitey_micro_gds.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class BookingServiceIntegrationTest {

    @Autowired
    private BookingService bookingService;

    @Test
    void createAndRetrieveBookingByPnr() {
        var segment1 = new SegmentDto(
                1,
                "FL101",
                "DEL",
                "BOM",
                Instant.parse("2026-12-25T08:00:00Z"),
                Instant.parse("2026-12-25T10:15:00Z"),
                "Y"
        );
        var journey1 = new JourneyDto("1", "DEL", "BOM", List.of(segment1));
        var pax1 = new PassengerDto("PAX-1", "Aarav", "Sharma", PassengerType.ADT);

        var request = new CreateBookingRequest(
                "INR",
                new BigDecimal("5499.00"),
                Map.of("1", journey1),
                Map.of("PAX-1", pax1)
        );

        BookingRecord created = bookingService.createBooking(request);

        assertThat(created.pnr()).hasSize(6);
        assertThat(created.status()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(created.journeys()).containsKey("1");
        assertThat(created.passengers()).containsKey("PAX-1");

        BookingRecord fetched = bookingService.getByPnr(created.pnr());
        assertThat(fetched.pnr()).isEqualTo(created.pnr());
        assertThat(fetched.journeys().get("1").segments()).hasSize(1);
        assertThat(fetched.passengers().get("PAX-1").firstName()).isEqualTo("Aarav");
    }
}
