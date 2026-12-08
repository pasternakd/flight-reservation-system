package com.flightreservation.flight_reservation_system.flight;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class FlightTest {

    private Flight flight;

    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;

    @BeforeEach
    void setUp() {
        departureTime = LocalDateTime.of(2027, 1, 10, 10, 0);
        arrivalTime = LocalDateTime.of(2027, 1, 10, 12, 30);

        flight = new Flight(
                "LO123",
                "WAW",
                "LHR",
                departureTime,
                arrivalTime
        );
    }

    @Test
    void shouldCreateFlightWithNormalizedValues() {
        Flight newFlight = new Flight(
                " lo123 ",
                " waw ",
                " lhr ",
                departureTime,
                arrivalTime
        );

        assertThat(newFlight.getFlightNumber()).isEqualTo("LO123");
        assertThat(newFlight.getDepartureAirport()).isEqualTo("WAW");
        assertThat(newFlight.getArrivalAirport()).isEqualTo("LHR");
        assertThat(newFlight.getDepartureTime()).isEqualTo(departureTime);
        assertThat(newFlight.getArrivalTime()).isEqualTo(arrivalTime);
    }

    @Test
    void shouldCalculateFlightDuration() {
        assertThat(flight.getDuration())
                .isEqualTo(Duration.ofHours(2).plusMinutes(30));
    }

    @Test
    void shouldUpdateFlightDetails() {
        LocalDateTime newDeparture = LocalDateTime.of(2027, 2, 15, 8, 0);
        LocalDateTime newArrival = LocalDateTime.of(2027, 2, 15, 11, 0);

        flight.update(
                "LO456",
                "KRK",
                "CDG",
                newDeparture,
                newArrival
        );

        assertThat(flight.getFlightNumber()).isEqualTo("LO456");
        assertThat(flight.getDepartureAirport()).isEqualTo("KRK");
        assertThat(flight.getArrivalAirport()).isEqualTo("CDG");
        assertThat(flight.getDepartureTime()).isEqualTo(newDeparture);
        assertThat(flight.getArrivalTime()).isEqualTo(newArrival);
    }

    @Test
    void shouldNormalizeValuesWhenUpdatingFlight() {
        flight.update(
                " lo456 ",
                " krk ",
                " cdg ",
                departureTime,
                arrivalTime
        );

        assertThat(flight.getFlightNumber()).isEqualTo("LO456");
        assertThat(flight.getDepartureAirport()).isEqualTo("KRK");
        assertThat(flight.getArrivalAirport()).isEqualTo("CDG");
    }

    @Test
    void shouldNotModifyFlightWhenUpdateContainsInvalidAirportCodes() {
        assertThatThrownBy(() -> flight.update(
                "LO456",
                "KRK",
                "KRK",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Departure and arrival airports must be different"
                );

        assertOriginalFlightDetails();
    }

    @Test
    void shouldNotModifyFlightWhenUpdateContainsInvalidFlightNumber() {
        assertThatThrownBy(() -> flight.update(
                "LO",
                "KRK",
                "CDG",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Flight number must look like LO123"
                );

        assertOriginalFlightDetails();
    }

    @Test
    void shouldNotModifyFlightWhenUpdateContainsInvalidTimes() {
        assertThatThrownBy(() -> flight.update(
                "LO456",
                "KRK",
                "CDG",
                arrivalTime,
                departureTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Arrival time must be after departure time"
                );

        assertOriginalFlightDetails();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "LO1",
            "LO123",
            "LO1234",
            "4U9525",
            "U29"
    })
    void shouldAcceptValidFlightNumbers(String flightNumber) {
        Flight newFlight = new Flight(
                flightNumber,
                "WAW",
                "LHR",
                departureTime,
                arrivalTime
        );

        assertThat(newFlight.getFlightNumber()).isEqualTo(flightNumber);
    }

    @Test
    void shouldAcceptFlightNumberWithMaximumSupportedLength() {
        Flight newFlight = new Flight(
                "LO1234",
                "WAW",
                "LHR",
                departureTime,
                arrivalTime
        );

        assertThat(newFlight.getFlightNumber()).hasSize(6);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "12345",
            "LO",
            "AB12345",
            "LO-123",
            "LO12345678",
            "!!!"
    })
    void shouldRejectInvalidFlightNumbers(String flightNumber) {
        assertThatThrownBy(() -> new Flight(
                flightNumber,
                "WAW",
                "LHR",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Flight number must look like LO123"
                );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void shouldRejectNullOrBlankFlightNumber(String flightNumber) {
        assertThatThrownBy(() -> new Flight(
                flightNumber,
                "WAW",
                "LHR",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Flight number cannot be empty");
    }

    @Test
    void shouldRejectInvalidDepartureAirportCode() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "WA",
                "LHR",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid departure airport code");
    }

    @Test
    void shouldRejectInvalidArrivalAirportCode() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "WAW",
                "LH",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid arrival airport code");
    }

    @Test
    void shouldRejectDepartureAirportCodeContainingNumbers() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "W1W",
                "LHR",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid departure airport code");
    }

    @Test
    void shouldRejectArrivalAirportCodeContainingNumbers() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "WAW",
                "L1R",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid arrival airport code");
    }

    @Test
    void shouldRejectBlankDepartureAirport() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                " ",
                "LHR",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Departure airport cannot be empty");
    }

    @Test
    void shouldRejectNullDepartureAirport() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                null,
                "LHR",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Departure airport cannot be empty");
    }

    @Test
    void shouldRejectBlankArrivalAirport() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "WAW",
                " ",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Arrival airport cannot be empty");
    }

    @Test
    void shouldRejectNullArrivalAirport() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "WAW",
                null,
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Arrival airport cannot be empty");
    }

    @Test
    void shouldRejectSameDepartureAndArrivalAirport() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "WAW",
                "WAW",
                departureTime,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Departure and arrival airports must be different"
                );
    }

    @Test
    void shouldRejectNullDepartureTime() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "WAW",
                "LHR",
                null,
                arrivalTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Flight dates cannot be null");
    }

    @Test
    void shouldRejectNullArrivalTime() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "WAW",
                "LHR",
                departureTime,
                null
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Flight dates cannot be null");
    }

    @Test
    void shouldRejectArrivalTimeBeforeDepartureTime() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "WAW",
                "LHR",
                arrivalTime,
                departureTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Arrival time must be after departure time"
                );
    }

    @Test
    void shouldRejectArrivalTimeEqualToDepartureTime() {
        assertThatThrownBy(() -> new Flight(
                "LO123",
                "WAW",
                "LHR",
                departureTime,
                departureTime
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Arrival time must be after departure time"
                );
    }

    private void assertOriginalFlightDetails() {
        assertThat(flight.getFlightNumber()).isEqualTo("LO123");
        assertThat(flight.getDepartureAirport()).isEqualTo("WAW");
        assertThat(flight.getArrivalAirport()).isEqualTo("LHR");
        assertThat(flight.getDepartureTime()).isEqualTo(departureTime);
        assertThat(flight.getArrivalTime()).isEqualTo(arrivalTime);
    }

    @Test
    void shouldCreateFlightWithScheduledStatus() {
        assertThat(flight.getStatus())
                .isEqualTo(FlightStatus.SCHEDULED);
    }

    @Test
    void shouldCancelScheduledFlight() {
        flight.cancel();

        assertThat(flight.getStatus())
                .isEqualTo(FlightStatus.CANCELLED);
    }

    @Test
    void shouldNotCancelAlreadyCancelledFlight() {
        flight.cancel();

        assertThatThrownBy(() -> flight.cancel())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Flight is already cancelled");

        assertThat(flight.getStatus())
                .isEqualTo(FlightStatus.CANCELLED);
    }

    @Test
    void shouldNotUpdateCancelledFlight() {
        flight.cancel();

        assertThatThrownBy(() -> flight.update(
                "LO456",
                "KRK",
                "CDG",
                LocalDateTime.of(2027, 2, 15, 8, 0),
                LocalDateTime.of(2027, 2, 15, 11, 0)
        ))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot update a cancelled flight");

        assertOriginalFlightDetails();

        assertThat(flight.getStatus())
                .isEqualTo(FlightStatus.CANCELLED);
    }
}