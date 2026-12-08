package com.flightreservation.flight_reservation_system.passenger.exception;

public class PassengerAlreadyExistsException extends RuntimeException {

    public PassengerAlreadyExistsException(String email) {
        super("Passenger with email " + email + " already exists");
    }
}