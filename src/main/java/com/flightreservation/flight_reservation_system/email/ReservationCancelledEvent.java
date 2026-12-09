package com.flightreservation.flight_reservation_system.email;

import java.util.List;

public record ReservationCancelledEvent(
        String recipient,
        String reservationNumber,
        String passengerName,
        List<EmailFlightDetails> flightDetails
) {}