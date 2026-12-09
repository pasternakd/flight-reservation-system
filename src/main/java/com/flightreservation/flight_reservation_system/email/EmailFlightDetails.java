package com.flightreservation.flight_reservation_system.email;

public record EmailFlightDetails(
        String flightNumber,
        String departureAirport,
        String arrivalAirport,
        String departureTime,
        String seatNumber,
        String segmentType
) {}