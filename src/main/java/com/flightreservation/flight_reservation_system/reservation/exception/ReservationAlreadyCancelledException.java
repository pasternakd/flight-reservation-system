package com.flightreservation.flight_reservation_system.reservation.exception;

public class ReservationAlreadyCancelledException extends RuntimeException {

    public ReservationAlreadyCancelledException() {
        super("Reservation is already cancelled");
    }
}