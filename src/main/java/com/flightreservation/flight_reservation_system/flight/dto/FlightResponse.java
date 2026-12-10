package com.flightreservation.flight_reservation_system.flight.dto;

import com.flightreservation.flight_reservation_system.flight.FlightStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Duration;
import java.time.LocalDateTime;

public record FlightResponse(

        @Schema(description = "Unique flight ID", example = "1")
        Long id,

        @Schema(description = "Flight number", example = "LO281")
        String flightNumber,

        @Schema(description = "Departure airport IATA code", example = "WAW")
        String departureAirport,

        @Schema(description = "Arrival airport IATA code", example = "LHR")
        String arrivalAirport,

        @Schema(description = "Scheduled departure date and time", example = "2027-06-15T10:30:00")
        LocalDateTime departureTime,

        @Schema(description = "Scheduled arrival date and time", example = "2027-06-15T12:45:00")
        LocalDateTime arrivalTime,

        @Schema(description = "Flight duration in ISO-8601 format", example = "PT2H15M")
        Duration duration,

        @Schema(description = "Current flight status", example = "SCHEDULED")
        FlightStatus status

) {
}