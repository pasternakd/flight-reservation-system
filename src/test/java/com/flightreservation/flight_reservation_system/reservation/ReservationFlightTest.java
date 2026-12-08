package com.flightreservation.flight_reservation_system.reservation;

import com.flightreservation.flight_reservation_system.flight.Flight;
import com.flightreservation.flight_reservation_system.passenger.Passenger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ReservationFlightTest {

    private Reservation reservation;
    private Flight flight;

    @BeforeEach
    void setUp() {
        Passenger passenger = new Passenger(
                "John",
                "Doe",
                "john.doe@example.com",
                "+48123456789"
        );

        reservation = new Reservation(passenger);
        flight = aFlight();
    }

    @Test
    void shouldCreateActiveReservationFlightWithNormalizedSeatNumber() {
        reservation.addFlight(flight, " 12a ", SegmentType.OUTBOUND);

        ReservationFlight segment = reservation.getFlights().getFirst();

        assertThat(segment.getSeatNumber()).isEqualTo("12A");
        assertThat(segment.getFlight()).isSameAs(flight);
        assertThat(segment.getReservation()).isSameAs(reservation);
        assertThat(segment.getSegmentType()).isEqualTo(SegmentType.OUTBOUND);
        assertThat(segment.isActive()).isTrue();
    }

    private Flight aFlight() {
        return new Flight(
                "LO123",
                "WAW",
                "LHR",
                LocalDateTime.of(2027, 5, 10, 10, 0),
                LocalDateTime.of(2027, 5, 10, 12, 30)
        );
    }
}