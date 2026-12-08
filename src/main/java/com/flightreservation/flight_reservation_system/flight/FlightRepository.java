package com.flightreservation.flight_reservation_system.flight;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    Optional<Flight> findByFlightNumberAndDepartureTime(
            String flightNumber,
            LocalDateTime departureTime
    );

    boolean existsByFlightNumberAndDepartureTime(
            String flightNumber,
            LocalDateTime departureTime
    );

    boolean existsByFlightNumberAndDepartureTimeAndIdNot(
            String flightNumber,
            LocalDateTime departureTime,
            Long id
    );

    List<Flight>
    findByDepartureAirportAndArrivalAirportAndDepartureTimeGreaterThanEqualAndDepartureTimeLessThanAndStatusOrderByDepartureTimeAsc(
            String departureAirport,
            String arrivalAirport,
            LocalDateTime startOfDay,
            LocalDateTime startOfNextDay,
            FlightStatus status
    );
}