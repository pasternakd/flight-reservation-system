package com.flightreservation.flight_reservation_system.reservation.dto;

import com.flightreservation.flight_reservation_system.reservation.SegmentType;

import java.time.LocalDateTime;

public record ReservationFlightResponse(
        String flightNumber,
        String departureAirport,
        String arrivalAirport,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        boolean departed,
        String seatNumber,
        SegmentType segmentType
) {}