package com.flightreservation.flight_reservation_system.passenger.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdatePassengerRequest(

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
        @Pattern(
                regexp = "^\\+?[0-9\\s()\\-]{7,25}$",
                message = "Please provide a valid phone number"
        )
        @Schema(description = "Passenger phone number", example = "+48123456789")
        String phoneNumber

) {}