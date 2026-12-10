package com.flightreservation.flight_reservation_system.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record ApiErrorResponse(

        @Schema(description = "Date and time when the error occurred")
        Instant timestamp,

        @Schema(description = "HTTP status code", example = "404")
        int status,

        @Schema(description = "HTTP error reason", example = "Not Found")
        String error,

        @Schema(description = "Detailed error message")
        String message,

        @Schema(description = "Request path", example = "/api/flights/1")
        String path
) {}