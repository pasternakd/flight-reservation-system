package com.flightreservation.flight_reservation_system.reservation;

import com.flightreservation.flight_reservation_system.flight.Flight;
import com.flightreservation.flight_reservation_system.passenger.Passenger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservationTest {

    private Passenger passenger;
    private Reservation reservation;
    private Flight outboundFlight;
    private Flight returnFlight;

    @BeforeEach
    void setUp() {
        passenger = new Passenger(
                "John",
                "Doe",
                "john.doe@example.com",
                "+48123456789"
        );

        reservation = new Reservation(passenger);

        outboundFlight = new Flight(
                "LO123",
                "WAW",
                "LHR",
                LocalDateTime.of(2027, 1, 10, 10, 0),
                LocalDateTime.of(2027, 1, 10, 12, 0)
        );

        returnFlight = new Flight(
                "LO124",
                "LHR",
                "WAW",
                LocalDateTime.of(2027, 1, 10, 14, 0),
                LocalDateTime.of(2027, 1, 10, 17, 0)
        );
    }

    @Test
    void shouldCreateConfirmedReservation() {
        assertThat(reservation.getPassenger()).isSameAs(passenger);
        assertThat(reservation.getStatus())
                .isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(reservation.getReservationNumber()).isNotBlank();
        assertThat(reservation.getReservationNumber()).hasSize(8);
        assertThat(reservation.getFlights()).isEmpty();
        assertThat(reservation.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldRejectNullPassenger() {
        assertThatThrownBy(() -> new Reservation(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Passenger cannot be null");
    }

    @Test
    void shouldAddOutboundFlight() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        assertThat(reservation.getFlights()).hasSize(1);

        ReservationFlight segment = reservation.getFlights().getFirst();

        assertThat(segment.getFlight()).isSameAs(outboundFlight);
        assertThat(segment.getSeatNumber()).isEqualTo("12A");
        assertThat(segment.getSegmentType()).isEqualTo(SegmentType.OUTBOUND);
        assertThat(segment.isActive()).isTrue();
    }

    @Test
    void shouldAddReturnFlightAfterOutboundFlight() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        reservation.addFlight(
                returnFlight,
                "15F",
                SegmentType.RETURN
        );

        assertThat(reservation.getFlights()).hasSize(2);

        assertThat(reservation.getFlights())
                .extracting(ReservationFlight::getSegmentType)
                .containsExactly(
                        SegmentType.OUTBOUND,
                        SegmentType.RETURN
                );
    }

    @Test
    void shouldNormalizeSeatNumberWhenAddingFlight() {
        reservation.addFlight(
                outboundFlight,
                " 12a ",
                SegmentType.OUTBOUND
        );

        assertThat(reservation.getFlights().getFirst().getSeatNumber())
                .isEqualTo("12A");
    }

    @Test
    void shouldRejectAddingFlightWithNullFlight() {
        assertThatThrownBy(() -> reservation.addFlight(
                null,
                "12A",
                SegmentType.OUTBOUND
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Flight cannot be null");

        assertThat(reservation.getFlights()).isEmpty();
    }

    @Test
    void shouldRejectAddingFlightWithNullSeatNumber() {
        assertThatThrownBy(() -> reservation.addFlight(
                outboundFlight,
                null,
                SegmentType.OUTBOUND
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Seat number cannot be null");

        assertThat(reservation.getFlights()).isEmpty();
    }

    @Test
    void shouldRejectAddingFlightWithNullSegmentType() {
        assertThatThrownBy(() -> reservation.addFlight(
                outboundFlight,
                "12A",
                null
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Segment type cannot be null");

        assertThat(reservation.getFlights()).isEmpty();
    }

    @Test
    void shouldRejectReturnFlightWithoutOutboundFlight() {
        assertThatThrownBy(() -> reservation.addFlight(
                returnFlight,
                "15F",
                SegmentType.RETURN
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining(
                        "Outbound flight must be added before return flight"
                );

        assertThat(reservation.getFlights()).isEmpty();
    }

    @Test
    void shouldRejectDuplicateSegmentType() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        assertThatThrownBy(() -> reservation.addFlight(
                outboundFlight,
                "13A",
                SegmentType.OUTBOUND
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining(
                        "A reservation cannot contain duplicate segment types"
                );

        assertThat(reservation.getFlights()).hasSize(1);
    }

    @Test
    void shouldRejectReturnFlightDepartingBeforeOutboundArrival() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        Flight invalidReturnFlight = new Flight(
                "LO125",
                "LHR",
                "WAW",
                LocalDateTime.of(2027, 1, 10, 11, 0),
                LocalDateTime.of(2027, 1, 10, 14, 0)
        );

        assertThatThrownBy(() -> reservation.addFlight(
                invalidReturnFlight,
                "15F",
                SegmentType.RETURN
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Return flight must depart after outbound flight arrives"
                );

        assertThat(reservation.getFlights()).hasSize(1);
    }

    @Test
    void shouldRejectReturnFlightWithIncorrectRoute() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        Flight invalidReturnFlight = new Flight(
                "LO125",
                "LHR",
                "KRK",
                LocalDateTime.of(2027, 1, 10, 14, 0),
                LocalDateTime.of(2027, 1, 10, 17, 0)
        );

        assertThatThrownBy(() -> reservation.addFlight(
                invalidReturnFlight,
                "15F",
                SegmentType.RETURN
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Return flight must follow the reverse airport route"
                );

        assertThat(reservation.getFlights()).hasSize(1);
    }

    @Test
    void shouldChangeSeatOnExistingSegment() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        reservation.changeSeat(SegmentType.OUTBOUND, "15f");

        assertThat(reservation.getFlights().getFirst().getSeatNumber())
                .isEqualTo("15F");
    }

    @Test
    void shouldRejectInvalidSeatNumberWhenChangingSeat() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        assertThatThrownBy(() -> reservation.changeSeat(
                SegmentType.OUTBOUND,
                "99Z"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid seat number");

        assertThat(reservation.getFlights().getFirst().getSeatNumber())
                .isEqualTo("12A");
    }

    @Test
    void shouldRejectChangingSeatWithNullSegmentType() {
        assertThatThrownBy(() -> reservation.changeSeat(
                null,
                "15F"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Segment type cannot be null");
    }

    @Test
    void shouldRejectChangingSeatWithNullSeatNumber() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        assertThatThrownBy(() -> reservation.changeSeat(
                SegmentType.OUTBOUND,
                null
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Seat number cannot be null");

        assertThat(reservation.getFlights().getFirst().getSeatNumber())
                .isEqualTo("12A");
    }

    @Test
    void shouldRejectChangingSeatForNonExistingSegment() {
        assertThatThrownBy(() -> reservation.changeSeat(
                SegmentType.RETURN,
                "15F"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Segment does not exist in this reservation"
                );
    }

    @Test
    void shouldCancelReservationAndDeactivateAllSegments() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        reservation.addFlight(
                returnFlight,
                "15F",
                SegmentType.RETURN
        );

        reservation.cancel();

        assertThat(reservation.getStatus())
                .isEqualTo(ReservationStatus.CANCELLED);

        assertThat(reservation.isCancelled()).isTrue();

        assertThat(reservation.getFlights())
                .allSatisfy(segment ->
                        assertThat(segment.isActive()).isFalse()
                );
    }

    @Test
    void shouldRejectCancellingAlreadyCancelledReservation() {
        reservation.cancel();

        assertThatThrownBy(reservation::cancel)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Reservation is already cancelled");
    }

    @Test
    void shouldRejectAddingFlightToCancelledReservation() {
        reservation.cancel();

        assertThatThrownBy(() -> reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining(
                        "Cannot modify a cancelled reservation"
                );

        assertThat(reservation.getFlights()).isEmpty();
    }

    @Test
    void shouldRejectModifyingCancelledReservation() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        reservation.cancel();

        assertThatThrownBy(() -> reservation.changeSeat(
                SegmentType.OUTBOUND,
                "15F"
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining(
                        "Cannot modify a cancelled reservation"
                );

        assertThat(reservation.getFlights().getFirst().getSeatNumber())
                .isEqualTo("12A");
    }

    @Test
    void shouldReturnUnmodifiableFlightsList() {
        reservation.addFlight(
                outboundFlight,
                "12A",
                SegmentType.OUTBOUND
        );

        assertThatThrownBy(() -> reservation.getFlights().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }
}