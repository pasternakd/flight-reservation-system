package com.flightreservation.flight_reservation_system.reservation.dto;

import com.flightreservation.flight_reservation_system.reservation.SegmentType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record ReservationFlightResponse(

        @Schema(description = "Flight number", example = "LO281")
        String flightNumber,

        @Schema(description = "Departure airport IATA code", example = "WAW")
        String departureAirport,

        @Schema(description = "Arrival airport IATA code", example = "LHR")
        String arrivalAirport,

        @Schema(description = "Scheduled departure date and time",
                example = "2027-06-15T10:30:00")
        LocalDateTime departureTime,

        @Schema(description = "Scheduled arrival date and time",
                example = "2027-06-15T12:45:00")
        LocalDateTime arrivalTime,

        @Schema(description = "Indicates whether the flight has already departed",
                example = "false")
        boolean departed,

        @Schema(description = "Assigned seat number", example = "12A")
        String seatNumber,

        @Schema(description = "Type of flight segment within the reservation",
                example = "OUTBOUND")
        SegmentType segmentType
) {}