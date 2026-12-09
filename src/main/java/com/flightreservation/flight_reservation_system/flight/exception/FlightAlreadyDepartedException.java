package com.flightreservation.flight_reservation_system.flight.exception;

public class FlightAlreadyDepartedException extends RuntimeException {

    public FlightAlreadyDepartedException(Long flightId) {
        super("Flight with ID " + flightId + " has already departed");
    }
}