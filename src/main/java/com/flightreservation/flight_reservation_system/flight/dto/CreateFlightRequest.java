package com.flightreservation.flight_reservation_system.flight.dto;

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
        String flightNumber,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}")
        String departureAirport,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}")
        String arrivalAirport,

        @NotNull
        @Future
        LocalDateTime departureTime,

        @NotNull
        @Future
        LocalDateTime arrivalTime

) {
}