package com.flightreservation.flight_reservation_system.reservation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationFlightRepository
        extends JpaRepository<ReservationFlight, Long> {

    List<ReservationFlight> findAllByFlight_IdAndActiveTrue(Long flightId);

    boolean existsByFlight_IdAndSeatNumberAndActiveTrue(
            Long flightId,
            String seatNumber
    );

    boolean existsByFlight_IdAndSeatNumberAndActiveTrueAndIdNot(
            Long flightId,
            String seatNumber,
            Long reservationFlightId
    );

    boolean existsByFlight_Id(Long flightId);

    boolean existsByFlight_IdAndActiveTrue(Long flightId);
}