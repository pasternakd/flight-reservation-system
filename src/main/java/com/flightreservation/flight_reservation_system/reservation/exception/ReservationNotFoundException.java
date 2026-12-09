package com.flightreservation.flight_reservation_system.reservation.exception;

public class ReservationNotFoundException extends RuntimeException {

    public ReservationNotFoundException(String reservationNumber) {
        super("Reservation with number " + reservationNumber + " not found");
    }
}