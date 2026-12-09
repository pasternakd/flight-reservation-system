package com.flightreservation.flight_reservation_system.passenger.exception;

public class PassengerHasReservationsException extends RuntimeException {

    public PassengerHasReservationsException(Long passengerId) {
        super("Cannot delete passenger with ID " + passengerId
                + " because they have reservations");
    }
}