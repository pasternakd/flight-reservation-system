package com.flightreservation.flight_reservation_system.reservation.dto;

import jakarta.validation.constraints.*;

public record CreateReservationRequest(

        @NotBlank
        @Size(max = 50)
        String firstName,

        @NotBlank
        @Size(max = 50)
        String lastName,

        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        @NotBlank
        @Pattern(regexp = "^\\+?[0-9\\s()\\-]{7,25}$")
        String phoneNumber,

        @NotNull
        @Positive
        Long outboundFlightId,

        @NotBlank
        @Size(max = 3)
        String outboundSeatNumber,

        @Positive
        Long returnFlightId,

        @Size(max = 3)
        String returnSeatNumber
) {}