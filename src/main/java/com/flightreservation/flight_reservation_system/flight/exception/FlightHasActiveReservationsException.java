package com.flightreservation.flight_reservation_system.flight.exception;

public class FlightHasActiveReservationsException extends RuntimeException {

    public FlightHasActiveReservationsException(Long flightId) {
        super("Cannot update flight with ID " + flightId
                + " because it has active reservations");
    }
}