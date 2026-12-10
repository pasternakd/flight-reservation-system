package com.flightreservation.flight_reservation_system.flight.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateFlightRequest(

        @NotBlank
        @Size(max = 6)
        @Pattern(regexp = "(?:[A-Z][A-Z0-9]|[0-9][A-Z])\\d{1,4}")
        @Schema(description = "Unique flight number", example = "LO281")
        String flightNumber,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}")
        @Schema(description = "Departure airport IATA code", example = "WAW")
        String departureAirport,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}")
        @Schema(description = "Arrival airport IATA code", example = "LHR")
        String arrivalAirport,

        @NotNull
        @Future
        @Schema(description = "Scheduled departure date and time", example = "2027-06-15T10:30:00")
        LocalDateTime departureTime,

        @NotNull
        @Future
        @Schema(description = "Scheduled arrival date and time", example = "2027-06-15T12:45:00")
        LocalDateTime arrivalTime

) {
}