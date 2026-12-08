package com.flightreservation.flight_reservation_system.flight.exception;

public class FlightNotFoundException extends RuntimeException {

    public FlightNotFoundException(Long id) {
        super("Flight with ID " + id + " not found");
    }
}