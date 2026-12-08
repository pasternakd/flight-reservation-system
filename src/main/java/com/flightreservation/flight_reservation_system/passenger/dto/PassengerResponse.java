package com.flightreservation.flight_reservation_system.passenger.dto;

public record PassengerResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber
) {}