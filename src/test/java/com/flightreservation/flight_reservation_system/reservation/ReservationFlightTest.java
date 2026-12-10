package com.flightreservation.flight_reservation_system.reservation;

import com.flightreservation.flight_reservation_system.flight.Flight;
import com.flightreservation.flight_reservation_system.passenger.Passenger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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

    @Test
    void shouldDeactivateReservationFlight() {
        reservation.addFlight(flight, "12A", SegmentType.OUTBOUND);

        ReservationFlight segment = reservation.getFlights().getFirst();

        segment.deactivate();

        assertThat(segment.isActive()).isFalse();
    }

    @Test
    void shouldChangeSeat() {
        reservation.addFlight(flight, "12A", SegmentType.OUTBOUND);

        ReservationFlight segment = reservation.getFlights().getFirst();

        segment.changeSeat("15B");

        assertThat(segment.getSeatNumber()).isEqualTo("15B");
    }

    @Test
    void shouldNormalizeNewSeatNumberWhenChangingSeat() {
        reservation.addFlight(flight, "12A", SegmentType.OUTBOUND);

        ReservationFlight segment = reservation.getFlights().getFirst();

        segment.changeSeat(" 15b ");

        assertThat(segment.getSeatNumber()).isEqualTo("15B");
    }

    @Test
    void shouldNotChangeSeatWhenReservationFlightIsInactive() {
        reservation.addFlight(flight, "12A", SegmentType.OUTBOUND);

        ReservationFlight segment = reservation.getFlights().getFirst();
        segment.deactivate();

        assertThatThrownBy(() -> segment.changeSeat("15B"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldNotChangeSeatToInvalidSeatNumber() {
        reservation.addFlight(flight, "12A", SegmentType.OUTBOUND);

        ReservationFlight segment = reservation.getFlights().getFirst();

        assertThatThrownBy(() -> segment.changeSeat("99Z"))
                .isInstanceOf(IllegalArgumentException.class);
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