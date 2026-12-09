package com.flightreservation.flight_reservation_system.email;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ReservationEmailListener {

    private final EmailService emailService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleReservationCreated(ReservationCreatedEvent event) {
        emailService.sendReservationConfirmation(
                event.recipient(),
                event.reservationNumber(),
                event.passengerName(),
                event.flightDetails()
        );
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleReservationCancelled(ReservationCancelledEvent event) {
        emailService.sendReservationCancellation(
                event.recipient(),
                event.reservationNumber(),
                event.passengerName(),
                event.flightDetails()
        );
    }
}