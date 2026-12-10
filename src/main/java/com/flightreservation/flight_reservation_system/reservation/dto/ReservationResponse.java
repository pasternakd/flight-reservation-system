package com.flightreservation.flight_reservation_system.reservation.dto;

import com.flightreservation.flight_reservation_system.passenger.dto.PassengerResponse;
import com.flightreservation.flight_reservation_system.reservation.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.OffsetDateTime;
import java.util.List;

public record ReservationResponse(

        @Schema(description = "Unique reservation ID", example = "1")
        Long id,

        @Schema(description = "Unique reservation number", example = "RES-2027-000001")
        String reservationNumber,

        @Schema(description = "Current reservation status", example = "CONFIRMED")
        ReservationStatus status,

        @Schema(description = "Date and time when the reservation was created",
                example = "2027-06-01T14:30:00+02:00")
        OffsetDateTime createdAt,

        @Schema(description = "Passenger assigned to the reservation")
        PassengerResponse passenger,

        @Schema(description = "Flights and seat assignments included in the reservation")
        List<ReservationFlightResponse> flights
) {}