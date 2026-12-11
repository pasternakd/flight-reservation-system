package com.flightreservation.flight_reservation_system.reservation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record CreateReservationRequest(

        @NotNull
        @Positive
        @Schema(description = "ID of the existing passenger", example = "1")
        Long passengerId,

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