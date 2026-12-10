package com.flightreservation.flight_reservation_system.passenger.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record PassengerResponse(

        @Schema(description = "Unique passenger ID", example = "1")
        Long id,

        @Schema(description = "Passenger first name", example = "John")
        String firstName,

        @Schema(description = "Passenger last name", example = "Doe")
        String lastName,

        @Schema(description = "Passenger email address", example = "john.doe@example.com")
        String email,

        @Schema(description = "Passenger phone number", example = "+48123456789")
        String phoneNumber

) {}