package com.flightreservation.flight_reservation_system.email;

import java.util.List;

public record ReservationCreatedEvent(
        String recipient,
        String reservationNumber,
        String passengerName,
        List<EmailFlightDetails> flightDetails
) {}