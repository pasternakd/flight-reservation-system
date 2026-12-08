package com.flightreservation.flight_reservation_system.flight.dto;

import com.flightreservation.flight_reservation_system.flight.FlightStatus;

import java.time.Duration;
import java.time.LocalDateTime;

public record FlightResponse(
        Long id,
        String flightNumber,
        String departureAirport,
        String arrivalAirport,
        LocalDateTime departureTime,
        LocalDateTime arrivalTime,
        Duration duration,
        FlightStatus status
) {
}
