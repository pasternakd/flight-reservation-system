package com.flightreservation.flight_reservation_system.reservation;


import com.flightreservation.flight_reservation_system.flight.Flight;
import com.flightreservation.flight_reservation_system.flight.SeatLayout;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "reservation_flights",
        indexes = {
                @Index(
                        name = "idx_reservation_flights_flight",
                        columnList = "flight_id"
                )
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_segment_type_per_reservation",
                        columnNames = {"reservation_id", "segment_type"}
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ReservationFlight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "flight_id", nullable = false)
    private Flight flight;

    @Column(name = "seat_number", nullable = false, length = 3)
    private String seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "segment_type", nullable = false, length = 10)
    private SegmentType segmentType;

    @Column(name = "active", nullable = false)
    private boolean active;

    ReservationFlight(
            Reservation reservation,
            Flight flight,
            String seatNumber,
            SegmentType segmentType
    ) {
        if (reservation == null) {
            throw new IllegalArgumentException(
                    "Reservation cannot be null"
            );
        }

        if (flight == null) {
            throw new IllegalArgumentException(
                    "Flight cannot be null"
            );
        }

        if (segmentType == null) {
            throw new IllegalArgumentException(
                    "Segment type cannot be null"
            );
        }

        this.reservation = reservation;
        this.flight = flight;
        this.seatNumber = SeatLayout.normalizeAndValidate(seatNumber);
        this.segmentType = segmentType;
        this.active = true;
    }

    void deactivate() {
        this.active = false;
    }

    void changeSeat(String newSeatNumber) {
        if (!active) {
            throw new IllegalStateException(
                    "Cannot change seat on an inactive reservation segment"
            );
        }

        this.seatNumber =
                SeatLayout.normalizeAndValidate(newSeatNumber);
    }
}