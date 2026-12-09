package com.flightreservation.flight_reservation_system.reservation.exception;

public class FlightNotBookableException extends RuntimeException {

    public FlightNotBookableException(Long flightId, String reason) {
        super("Flight with ID " + flightId + " cannot be booked: " + reason);
    }
}