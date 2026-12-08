package com.flightreservation.flight_reservation_system.passenger.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreatePassengerRequest(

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
        @Pattern(
                regexp = "^\\+?[0-9\\s()\\-]{7,25}$",
                message = "Please provide a valid phone number"
        )
        String phoneNumber

) {}