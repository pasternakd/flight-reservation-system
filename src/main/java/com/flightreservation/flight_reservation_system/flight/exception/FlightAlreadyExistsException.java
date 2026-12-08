package com.flightreservation.flight_reservation_system.flight.exception;

public class FlightAlreadyExistsException extends RuntimeException {

    public FlightAlreadyExistsException() {
        super("Flight with this number and departure time already exists");
    }
}