package com.flightreservation.flight_reservation_system.reservation;

import com.flightreservation.flight_reservation_system.flight.Flight;
import com.flightreservation.flight_reservation_system.passenger.Passenger;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation {

    private static final String RESERVATION_CHARACTERS =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    private static final int RESERVATION_NUMBER_LENGTH = 8;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reservation_number", nullable = false, unique = true, length = 8)
    private String reservationNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "passenger_id", nullable = false)
    private Passenger passenger;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @OneToMany(
            mappedBy = "reservation",
            cascade = CascadeType.PERSIST,
            fetch = FetchType.LAZY
    )
    private List<ReservationFlight> flights = new ArrayList<>();

    public Reservation(Passenger passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger cannot be null");
        }

        this.reservationNumber = generateReservationNumber();
        this.passenger = passenger;
        this.status = ReservationStatus.CONFIRMED;
        this.createdAt = OffsetDateTime.now();
    }

    public void addFlight(
            Flight flight,
            String seatNumber,
            SegmentType segmentType
    ) {
        if (status != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Cannot modify a cancelled reservation"
            );
        }

        if (flight == null) {
            throw new IllegalArgumentException("Flight cannot be null");
        }

        if (seatNumber == null) {
            throw new IllegalArgumentException("Seat number cannot be null");
        }

        if (segmentType == null) {
            throw new IllegalArgumentException("Segment type cannot be null");
        }

        if (flights.stream().anyMatch(
                existing -> existing.getSegmentType() == segmentType
        )) {
            throw new IllegalStateException(
                    "A reservation cannot contain duplicate segment types"
            );
        }

        if (segmentType == SegmentType.RETURN) {
            ReservationFlight outbound = flights.stream()
                    .filter(existing ->
                            existing.getSegmentType() == SegmentType.OUTBOUND)
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Outbound flight must be added before return flight"
                    ));

            Flight outboundFlight = outbound.getFlight();

            if (!flight.getDepartureTime().isAfter(
                    outboundFlight.getArrivalTime()
            )) {
                throw new IllegalArgumentException(
                        "Return flight must depart after outbound flight arrives"
                );
            }

            if (!flight.getDepartureAirport().equals(
                    outboundFlight.getArrivalAirport()
            ) || !flight.getArrivalAirport().equals(
                    outboundFlight.getDepartureAirport()
            )) {
                throw new IllegalArgumentException(
                        "Return flight must follow the reverse airport route"
                );
            }
        }

        ReservationFlight reservationFlight =
                new ReservationFlight(this, flight, seatNumber, segmentType);

        flights.add(reservationFlight);
    }

    public void cancel() {
        if (status == ReservationStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Reservation is already cancelled"
            );
        }

        flights.forEach(ReservationFlight::deactivate);
        status = ReservationStatus.CANCELLED;
    }

    public void changeSeat(SegmentType segmentType, String newSeatNumber) {
        if (status != ReservationStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Cannot modify a cancelled reservation"
            );
        }

        if (segmentType == null) {
            throw new IllegalArgumentException(
                    "Segment type cannot be null"
            );
        }

        if (newSeatNumber == null) {
            throw new IllegalArgumentException(
                    "Seat number cannot be null"
            );
        }

        ReservationFlight segment = flights.stream()
                .filter(flight -> flight.getSegmentType() == segmentType)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Segment does not exist in this reservation"
                ));

        segment.changeSeat(newSeatNumber);
    }

    public List<ReservationFlight> getFlights() {
        return Collections.unmodifiableList(flights);
    }

    public boolean isCancelled() {
        return status == ReservationStatus.CANCELLED;
    }

    private String generateReservationNumber() {
        StringBuilder reservationNumber = new StringBuilder(
                RESERVATION_NUMBER_LENGTH
        );

        for (int i = 0; i < RESERVATION_NUMBER_LENGTH; i++) {
            int index = SECURE_RANDOM.nextInt(
                    RESERVATION_CHARACTERS.length()
            );

            reservationNumber.append(
                    RESERVATION_CHARACTERS.charAt(index)
            );
        }

        return reservationNumber.toString();
    }
}