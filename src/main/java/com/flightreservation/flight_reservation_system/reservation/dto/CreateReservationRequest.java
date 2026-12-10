package com.flightreservation.flight_reservation_system.reservation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record CreateReservationRequest(

        @NotBlank
        @Size(max = 50)
        @Schema(description = "Passenger first name", example = "John")
        String firstName,

        @NotBlank
        @Size(max = 50)
        @Schema(description = "Passenger last name", example = "Doe")
        String lastName,

        @NotBlank
        @Email
        @Size(max = 254)
        @Schema(description = "Passenger email address", example = "john.doe@example.com")
        String email,

        @NotBlank
        @Pattern(regexp = "^\\+?[0-9\\s()\\-]{7,25}$")
        @Schema(description = "Passenger phone number", example = "+48123456789")
        String phoneNumber,

        @NotNull
        @Positive
        @Schema(description = "ID of the outbound flight", example = "1")
        Long outboundFlightId,

        @NotBlank
        @Size(max = 3)
        @Schema(description = "Seat number for the outbound flight", example = "12A")
        String outboundSeatNumber,

        @Positive
        @Schema(description = "ID of the return flight. Null for one-way reservations", example = "2", nullable = true)
        Long returnFlightId,

        @Size(max = 3)
        @Schema(description = "Seat number for the return flight. Null for one-way reservations", example = "14B", nullable = true)
        String returnSeatNumber
) {}