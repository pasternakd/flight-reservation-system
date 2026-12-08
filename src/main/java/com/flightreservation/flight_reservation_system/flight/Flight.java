package com.flightreservation.flight_reservation_system.flight;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.regex.Pattern;

@Entity
@Table(
        name = "flights",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_flight_number_departure_time",
                        columnNames = {"flight_number", "departure_time"}
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Flight {

    private static final Pattern FLIGHT_NUMBER_PATTERN =
            Pattern.compile("(?:[A-Z][A-Z0-9]|[0-9][A-Z])\\d{1,4}");

    private static final Pattern AIRPORT_CODE_PATTERN =
            Pattern.compile("[A-Z]{3}");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 6)
    private String flightNumber;

    @Column(nullable = false, length = 3)
    private String departureAirport;

    @Column(nullable = false, length = 3)
    private String arrivalAirport;

    @Column(nullable = false)
    private LocalDateTime departureTime;

    @Column(nullable = false)
    private LocalDateTime arrivalTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FlightStatus status = FlightStatus.SCHEDULED;

    public Flight(
            String flightNumber,
            String departureAirport,
            String arrivalAirport,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime
    ) {
        applyDetails(
                flightNumber,
                departureAirport,
                arrivalAirport,
                departureTime,
                arrivalTime
        );
    }

    public void update(
            String flightNumber,
            String departureAirport,
            String arrivalAirport,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime
    ) {
        if (status == FlightStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Cannot update a cancelled flight"
            );
        }
        applyDetails(
                flightNumber,
                departureAirport,
                arrivalAirport,
                departureTime,
                arrivalTime
        );
    }

    private void applyDetails(
            String flightNumber,
            String departureAirport,
            String arrivalAirport,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime
    ) {
        String normalizedFlightNumber =
                normalize(flightNumber, "Flight number").toUpperCase(Locale.ROOT);

        String normalizedDepartureAirport =
                normalize(departureAirport, "Departure airport").toUpperCase(Locale.ROOT);

        String normalizedArrivalAirport =
                normalize(arrivalAirport, "Arrival airport").toUpperCase(Locale.ROOT);

        if (!FLIGHT_NUMBER_PATTERN.matcher(normalizedFlightNumber).matches()) {
            throw new IllegalArgumentException(
                    "Flight number must look like LO123"
            );
        }

        if (!AIRPORT_CODE_PATTERN.matcher(normalizedDepartureAirport).matches()) {
            throw new IllegalArgumentException(
                    "Invalid departure airport code"
            );
        }

        if (!AIRPORT_CODE_PATTERN.matcher(normalizedArrivalAirport).matches()) {
            throw new IllegalArgumentException(
                    "Invalid arrival airport code"
            );
        }

        if (normalizedDepartureAirport.equals(normalizedArrivalAirport)) {
            throw new IllegalArgumentException(
                    "Departure and arrival airports must be different"
            );
        }

        if (departureTime == null || arrivalTime == null) {
            throw new IllegalArgumentException(
                    "Flight dates cannot be null"
            );
        }

        if (!arrivalTime.isAfter(departureTime)) {
            throw new IllegalArgumentException(
                    "Arrival time must be after departure time"
            );
        }

        this.flightNumber = normalizedFlightNumber;
        this.departureAirport = normalizedDepartureAirport;
        this.arrivalAirport = normalizedArrivalAirport;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
    }

    public Duration getDuration() {
        return Duration.between(departureTime, arrivalTime);
    }

    public void cancel() {
        if (status == FlightStatus.CANCELLED) {
            throw new IllegalStateException("Flight is already cancelled");
        }

        this.status = FlightStatus.CANCELLED;
    }

    private static String normalize(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty"
            );
        }

        return value.trim();
    }
}