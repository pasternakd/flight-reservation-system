package com.flightreservation.flight_reservation_system.flight;

import com.flightreservation.flight_reservation_system.flight.dto.CreateFlightRequest;
import com.flightreservation.flight_reservation_system.flight.dto.FlightResponse;
import com.flightreservation.flight_reservation_system.flight.dto.UpdateFlightRequest;
import com.flightreservation.flight_reservation_system.flight.exception.FlightAlreadyExistsException;
import com.flightreservation.flight_reservation_system.flight.exception.FlightHasActiveReservationsException;
import com.flightreservation.flight_reservation_system.flight.exception.FlightNotFoundException;
import com.flightreservation.flight_reservation_system.reservation.Reservation;
import com.flightreservation.flight_reservation_system.reservation.ReservationFlight;
import com.flightreservation.flight_reservation_system.reservation.ReservationFlightRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FlightService {

    private final FlightRepository flightRepository;
    private final ReservationFlightRepository reservationFlightRepository;

    @Transactional
    public FlightResponse createFlight(CreateFlightRequest request) {

        String normalizedFlightNumber =
                request.flightNumber().trim().toUpperCase(Locale.ROOT);

        boolean flightExists = flightRepository
                .existsByFlightNumberAndDepartureTime(
                        normalizedFlightNumber,
                        request.departureTime()
                );

        if (flightExists) {
            throw new FlightAlreadyExistsException();
        }

        Flight flight = new Flight(
                request.flightNumber(),
                request.departureAirport(),
                request.arrivalAirport(),
                request.departureTime(),
                request.arrivalTime()
        );

        Flight savedFlight = flightRepository.save(flight);

        return mapToResponse(savedFlight);
    }

    public FlightResponse getFlightById(Long id) {

        Flight flight = findFlightById(id);

        return mapToResponse(flight);
    }

    public List<FlightResponse> getAllFlights() {

        return flightRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public FlightResponse updateFlight(
            Long id,
            UpdateFlightRequest request
    ) {

        Flight flight = findFlightById(id);

        boolean hasActiveReservations =
                reservationFlightRepository.existsByFlight_IdAndActiveTrue(id);

        if (hasActiveReservations) {
            throw new FlightHasActiveReservationsException(id);
        }

        String normalizedFlightNumber =
                request.flightNumber().trim().toUpperCase(Locale.ROOT);

        boolean flightExists = flightRepository
                .existsByFlightNumberAndDepartureTimeAndIdNot(
                        normalizedFlightNumber,
                        request.departureTime(),
                        id
                );

        if (flightExists) {
            throw new FlightAlreadyExistsException();
        }

        flight.update(
                request.flightNumber(),
                request.departureAirport(),
                request.arrivalAirport(),
                request.departureTime(),
                request.arrivalTime()
        );

        return mapToResponse(flight);
    }

    @Transactional
    public FlightResponse cancelFlight(Long id) {

        Flight flight = findFlightById(id);

        flight.cancel();

        List<ReservationFlight> activeSegments =
                reservationFlightRepository
                        .findAllByFlight_IdAndActiveTrue(id);

        Set<Long> cancelledReservationIds = new HashSet<>();

        for (ReservationFlight segment : activeSegments) {
            Reservation reservation = segment.getReservation();

            if (cancelledReservationIds.add(reservation.getId())) {
                reservation.cancel();
            }
        }

        return mapToResponse(flight);
    }

    @Transactional
    public void deleteFlight(Long id) {

        Flight flight = findFlightById(id);

        boolean hasReservations =
                reservationFlightRepository.existsByFlight_Id(id);

        if (hasReservations) {
            throw new IllegalStateException(
                    "Cannot delete a flight that has reservation history"
            );
        }

        flightRepository.delete(flight);
    }

    public List<FlightResponse> searchFlights(
            String departureAirport,
            String arrivalAirport,
            LocalDate departureDate
    ) {

        if (departureAirport == null || departureAirport.isBlank()) {
            throw new IllegalArgumentException(
                    "Departure airport cannot be empty"
            );
        }

        if (arrivalAirport == null || arrivalAirport.isBlank()) {
            throw new IllegalArgumentException(
                    "Arrival airport cannot be empty"
            );
        }

        if (departureDate == null) {
            throw new IllegalArgumentException(
                    "Departure date cannot be null"
            );
        }

        String normalizedDepartureAirport =
                departureAirport.trim().toUpperCase(Locale.ROOT);

        String normalizedArrivalAirport =
                arrivalAirport.trim().toUpperCase(Locale.ROOT);

        LocalDate nextDay = departureDate.plusDays(1);

        return flightRepository
                .findByDepartureAirportAndArrivalAirportAndDepartureTimeGreaterThanEqualAndDepartureTimeLessThanAndStatusOrderByDepartureTimeAsc(
                        normalizedDepartureAirport,
                        normalizedArrivalAirport,
                        departureDate.atStartOfDay(),
                        nextDay.atStartOfDay(),
                        FlightStatus.SCHEDULED
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private Flight findFlightById(Long id) {

        return flightRepository.findById(id)
                .orElseThrow(() -> new FlightNotFoundException(id));
    }

    private FlightResponse mapToResponse(Flight flight) {

        return new FlightResponse(
                flight.getId(),
                flight.getFlightNumber(),
                flight.getDepartureAirport(),
                flight.getArrivalAirport(),
                flight.getDepartureTime(),
                flight.getArrivalTime(),
                flight.getDuration(),
                flight.getStatus()
        );
    }
}