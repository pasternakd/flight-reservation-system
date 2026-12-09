package com.flightreservation.flight_reservation_system.reservation.dto;

import com.flightreservation.flight_reservation_system.passenger.dto.PassengerResponse;
import com.flightreservation.flight_reservation_system.reservation.ReservationStatus;

import java.time.OffsetDateTime;
import java.util.List;

public record ReservationResponse(
        Long id,
        String reservationNumber,
        ReservationStatus status,
        OffsetDateTime createdAt,
        PassengerResponse passenger,
        List<ReservationFlightResponse> flights
) {}