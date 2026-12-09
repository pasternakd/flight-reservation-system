package com.flightreservation.flight_reservation_system.reservation.exception;

public class SeatAlreadyReservedException extends RuntimeException {

    public SeatAlreadyReservedException(String seatNumber) {
        super("Seat " + seatNumber + " is already reserved");
    }
}