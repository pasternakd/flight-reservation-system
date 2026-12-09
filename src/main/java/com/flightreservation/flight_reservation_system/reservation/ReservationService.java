package com.flightreservation.flight_reservation_system.reservation;

import com.flightreservation.flight_reservation_system.email.EmailFlightDetails;
import com.flightreservation.flight_reservation_system.email.ReservationCancelledEvent;
import com.flightreservation.flight_reservation_system.email.ReservationCreatedEvent;
import com.flightreservation.flight_reservation_system.flight.Flight;
import com.flightreservation.flight_reservation_system.flight.FlightRepository;
import com.flightreservation.flight_reservation_system.flight.FlightStatus;
import com.flightreservation.flight_reservation_system.flight.SeatLayout;
import com.flightreservation.flight_reservation_system.flight.exception.FlightAlreadyDepartedException;
import com.flightreservation.flight_reservation_system.flight.exception.FlightNotFoundException;
import com.flightreservation.flight_reservation_system.passenger.Passenger;
import com.flightreservation.flight_reservation_system.passenger.PassengerRepository;
import com.flightreservation.flight_reservation_system.passenger.dto.PassengerResponse;
import com.flightreservation.flight_reservation_system.reservation.dto.CreateReservationRequest;
import com.flightreservation.flight_reservation_system.reservation.dto.ReservationFlightResponse;
import com.flightreservation.flight_reservation_system.reservation.dto.ReservationResponse;
import com.flightreservation.flight_reservation_system.reservation.exception.FlightNotBookableException;
import com.flightreservation.flight_reservation_system.reservation.exception.ReservationAlreadyCancelledException;
import com.flightreservation.flight_reservation_system.reservation.exception.ReservationNotFoundException;
import com.flightreservation.flight_reservation_system.reservation.exception.SeatAlreadyReservedException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.format.DateTimeFormatter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {

    private static final DateTimeFormatter EMAIL_DATE_FORMATTER =
            DateTimeFormatter.ofPattern(
                    "dd MMMM yyyy 'at' HH:mm",
                    Locale.ENGLISH
            );

    private final ReservationRepository reservationRepository;
    private final ReservationFlightRepository reservationFlightRepository;
    private final FlightRepository flightRepository;
    private final PassengerRepository passengerRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public ReservationResponse createReservation(
            CreateReservationRequest request
    ) {
        validateReturnFlightData(request);

        Flight outboundFlight = findBookableFlight(
                request.outboundFlightId()
        );

        String outboundSeat = SeatLayout.normalizeAndValidate(
                request.outboundSeatNumber()
        );

        validateSeatAvailability(
                outboundFlight.getId(),
                outboundSeat
        );

        Flight returnFlight = null;
        String returnSeat = null;

        if (request.returnFlightId() != null) {
            returnFlight = findBookableFlight(
                    request.returnFlightId()
            );

            returnSeat = SeatLayout.normalizeAndValidate(
                    request.returnSeatNumber()
            );

            validateSeatAvailability(
                    returnFlight.getId(),
                    returnSeat
            );
        }

        Passenger passenger = findOrCreatePassenger(request);

        Reservation reservation = new Reservation(passenger);

        reservation.addFlight(
                outboundFlight,
                outboundSeat,
                SegmentType.OUTBOUND
        );

        if (returnFlight != null) {
            reservation.addFlight(
                    returnFlight,
                    returnSeat,
                    SegmentType.RETURN
            );
        }

        Reservation savedReservation = reservationRepository.save(
                reservation
        );

        List<EmailFlightDetails> flightDetails =
                buildFlightDetails(savedReservation);

        Passenger savedPassenger = savedReservation.getPassenger();

        String passengerName = savedPassenger.getFirstName()
                + " "
                + savedPassenger.getLastName();

        eventPublisher.publishEvent(
                new ReservationCreatedEvent(
                        savedPassenger.getEmail(),
                        savedReservation.getReservationNumber(),
                        passengerName,
                        flightDetails
                )
        );

        return mapToResponse(savedReservation);
    }

    public ReservationResponse getReservationByNumber(
            String reservationNumber
    ) {
        return mapToResponse(
                findReservationByNumber(reservationNumber)
        );
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<String> getAvailableSeats(Long flightId) {
        findBookableFlight(flightId);

        Set<String> occupiedSeats = reservationFlightRepository
                .findAllByFlight_IdAndActiveTrue(flightId)
                .stream()
                .map(ReservationFlight::getSeatNumber)
                .collect(Collectors.toSet());

        return SeatLayout.allSeats()
                .stream()
                .filter(seat -> !occupiedSeats.contains(seat))
                .toList();
    }

    @Transactional
    public ReservationResponse changeSeat(
            String reservationNumber,
            SegmentType segmentType,
            String newSeatNumber
    ) {
        Reservation reservation = findReservationByNumber(
                reservationNumber
        );

        if (reservation.isCancelled()) {
            throw new ReservationAlreadyCancelledException();
        }

        if (segmentType == null) {
            throw new IllegalArgumentException(
                    "Segment type cannot be null"
            );
        }

        ReservationFlight segment = reservation.getFlights()
                .stream()
                .filter(flight ->
                        flight.getSegmentType() == segmentType
                )
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Segment does not exist in this reservation"
                ));

        Flight flight = segment.getFlight();

        requireBookable(flight);

        String normalizedSeat = SeatLayout.normalizeAndValidate(
                newSeatNumber
        );

        validateSeatAvailabilityForChange(
                flight.getId(),
                normalizedSeat,
                segment.getId()
        );

        reservation.changeSeat(segmentType, normalizedSeat);

        return mapToResponse(reservation);
    }

    @Transactional
    public void cancelReservation(String reservationNumber) {
        Reservation reservation = findReservationByNumber(
                reservationNumber
        );

        if (reservation.isCancelled()) {
            throw new ReservationAlreadyCancelledException();
        }

        for (ReservationFlight segment : reservation.getFlights()) {
            Flight flight = segment.getFlight();

            if (isInPast(flight.getDepartureTime())) {
                throw new FlightAlreadyDepartedException(flight.getId());
            }
        }

        Passenger passenger = reservation.getPassenger();

        String passengerName = passenger.getFirstName()
                + " "
                + passenger.getLastName();

        List<EmailFlightDetails> flightDetails =
                buildFlightDetails(reservation);

        reservation.cancel();

        eventPublisher.publishEvent(
                new ReservationCancelledEvent(
                        passenger.getEmail(),
                        reservation.getReservationNumber(),
                        passengerName,
                        flightDetails
                )
        );
    }

    private Passenger findOrCreatePassenger(
            CreateReservationRequest request
    ) {
        Passenger candidate = new Passenger(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phoneNumber()
        );

        return passengerRepository.findByEmail(candidate.getEmail())
                .orElseGet(() -> passengerRepository.save(candidate));
    }

    private Flight findBookableFlight(Long flightId) {
        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() -> new FlightNotFoundException(flightId));

        requireBookable(flight);

        return flight;
    }

    private void requireBookable(Flight flight) {
        if (flight.getStatus() != FlightStatus.SCHEDULED) {
            throw new FlightNotBookableException(
                    flight.getId(),
                    "flight is cancelled"
            );
        }

        if (isInPast(flight.getDepartureTime())) {
            throw new FlightAlreadyDepartedException(flight.getId());
        }
    }

    private boolean isInPast(LocalDateTime dateTime) {
        return !dateTime.isAfter(LocalDateTime.now());
    }

    private void validateSeatAvailability(
            Long flightId,
            String seatNumber
    ) {
        boolean alreadyReserved =
                reservationFlightRepository
                        .existsByFlight_IdAndSeatNumberAndActiveTrue(
                                flightId,
                                seatNumber
                        );

        if (alreadyReserved) {
            throw new SeatAlreadyReservedException(seatNumber);
        }
    }

    private void validateSeatAvailabilityForChange(
            Long flightId,
            String seatNumber,
            Long reservationFlightId
    ) {
        boolean alreadyReserved =
                reservationFlightRepository
                        .existsByFlight_IdAndSeatNumberAndActiveTrueAndIdNot(
                                flightId,
                                seatNumber,
                                reservationFlightId
                        );

        if (alreadyReserved) {
            throw new SeatAlreadyReservedException(seatNumber);
        }
    }

    private void validateReturnFlightData(
            CreateReservationRequest request
    ) {
        boolean hasReturnFlight = request.returnFlightId() != null;
        boolean hasReturnSeat = request.returnSeatNumber() != null
                && !request.returnSeatNumber().isBlank();

        if (hasReturnFlight != hasReturnSeat) {
            throw new IllegalArgumentException(
                    "Return flight ID and return seat number "
                            + "must be provided together"
            );
        }

        if (hasReturnFlight
                && request.outboundFlightId().equals(
                request.returnFlightId()
        )) {
            throw new IllegalArgumentException(
                    "Outbound and return flights must be different"
            );
        }
    }

    private Reservation findReservationByNumber(
            String reservationNumber
    ) {
        if (reservationNumber == null || reservationNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Reservation number cannot be empty"
            );
        }

        String normalizedNumber = reservationNumber
                .trim()
                .toUpperCase(Locale.ROOT);

        return reservationRepository
                .findByReservationNumber(normalizedNumber)
                .orElseThrow(() ->
                        new ReservationNotFoundException(normalizedNumber)
                );
    }

    private ReservationResponse mapToResponse(
            Reservation reservation
    ) {
        Passenger passenger = reservation.getPassenger();

        PassengerResponse passengerResponse = new PassengerResponse(
                passenger.getId(),
                passenger.getFirstName(),
                passenger.getLastName(),
                passenger.getEmail(),
                passenger.getPhoneNumber()
        );

        List<ReservationFlightResponse> flightResponses =
                reservation.getFlights()
                        .stream()
                        .map(segment -> {
                            Flight flight = segment.getFlight();

                            return new ReservationFlightResponse(
                                    flight.getFlightNumber(),
                                    flight.getDepartureAirport(),
                                    flight.getArrivalAirport(),
                                    flight.getDepartureTime(),
                                    flight.getArrivalTime(),
                                    isInPast(flight.getDepartureTime()),
                                    segment.getSeatNumber(),
                                    segment.getSegmentType()
                            );
                        })
                        .toList();

        return new ReservationResponse(
                reservation.getId(),
                reservation.getReservationNumber(),
                reservation.getStatus(),
                reservation.getCreatedAt(),
                passengerResponse,
                flightResponses
        );
    }

    private List<EmailFlightDetails> buildFlightDetails(
            Reservation reservation
    ) {
        return reservation.getFlights()
                .stream()
                .map(segment -> {
                    Flight flight = segment.getFlight();

                    String departureTime = flight.getDepartureTime()
                            .format(EMAIL_DATE_FORMATTER);

                    return new EmailFlightDetails(
                            flight.getFlightNumber(),
                            flight.getDepartureAirport(),
                            flight.getArrivalAirport(),
                            departureTime,
                            segment.getSeatNumber(),
                            segment.getSegmentType().name()
                    );
                })
                .toList();
    }
}