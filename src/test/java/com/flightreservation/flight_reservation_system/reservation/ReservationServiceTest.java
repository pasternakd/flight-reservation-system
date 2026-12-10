package com.flightreservation.flight_reservation_system.reservation;

import com.flightreservation.flight_reservation_system.email.EmailFlightDetails;
import com.flightreservation.flight_reservation_system.email.ReservationCreatedEvent;
import com.flightreservation.flight_reservation_system.email.ReservationCancelledEvent;
import com.flightreservation.flight_reservation_system.flight.Flight;
import com.flightreservation.flight_reservation_system.flight.FlightRepository;
import com.flightreservation.flight_reservation_system.flight.FlightStatus;
import com.flightreservation.flight_reservation_system.flight.exception.FlightAlreadyDepartedException;
import com.flightreservation.flight_reservation_system.flight.exception.FlightNotFoundException;
import com.flightreservation.flight_reservation_system.passenger.Passenger;
import com.flightreservation.flight_reservation_system.passenger.PassengerRepository;
import com.flightreservation.flight_reservation_system.reservation.dto.CreateReservationRequest;
import com.flightreservation.flight_reservation_system.reservation.dto.ReservationResponse;
import com.flightreservation.flight_reservation_system.reservation.exception.FlightNotBookableException;
import com.flightreservation.flight_reservation_system.reservation.exception.ReservationAlreadyCancelledException;
import com.flightreservation.flight_reservation_system.reservation.exception.ReservationNotFoundException;
import com.flightreservation.flight_reservation_system.reservation.exception.SeatAlreadyReservedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ReservationFlightRepository reservationFlightRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private ReservationService reservationService;

    private Passenger passenger;

    @BeforeEach
    void setUp() {
        passenger = new Passenger(
                "John",
                "Smith",
                "john.smith@example.com",
                "+48123456789"
        );
    }

    @Test
    void shouldCreateReservation() {
        Flight outboundFlight = createOutboundFlight();

        CreateReservationRequest request = createRequest(
                1L, "14A", null, null
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(outboundFlight));

        when(passengerRepository.findByEmail("john.smith@example.com"))
                .thenReturn(Optional.of(passenger));

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response =
                reservationService.createReservation(request);

        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(response.passenger().email())
                .isEqualTo("john.smith@example.com");
        assertThat(response.flights()).hasSize(1);
        assertThat(response.flights().get(0).flightNumber())
                .isEqualTo("LO123");
        assertThat(response.flights().get(0).seatNumber())
                .isEqualTo("14A");
        assertThat(response.flights().get(0).segmentType())
                .isEqualTo(SegmentType.OUTBOUND);

        verify(reservationRepository).save(any(Reservation.class));
        verify(eventPublisher).publishEvent(any(ReservationCreatedEvent.class));
    }

    @Test
    void shouldCreateReservationWithNewPassenger() {
        Flight outboundFlight = createOutboundFlight();

        CreateReservationRequest request = createRequest(
                1L, "14A", null, null
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(outboundFlight));

        when(passengerRepository.findByEmail("john.smith@example.com"))
                .thenReturn(Optional.empty());

        when(passengerRepository.save(any(Passenger.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response =
                reservationService.createReservation(request);

        assertThat(response.passenger().email())
                .isEqualTo("john.smith@example.com");

        verify(passengerRepository).save(any(Passenger.class));
        verify(reservationRepository).save(any(Reservation.class));
        verify(eventPublisher).publishEvent(any(ReservationCreatedEvent.class));
    }

    @Test
    void shouldCreateRoundTripReservation() {
        Flight outboundFlight = createOutboundFlight();
        Flight returnFlight = createReturnFlight();

        CreateReservationRequest request = createRequest(
                1L, "14A", 2L, "15B"
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(outboundFlight));

        when(flightRepository.findById(2L))
                .thenReturn(Optional.of(returnFlight));

        when(passengerRepository.findByEmail("john.smith@example.com"))
                .thenReturn(Optional.of(passenger));

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response =
                reservationService.createReservation(request);

        assertThat(response.flights()).hasSize(2);

        assertThat(response.flights())
                .extracting("segmentType")
                .containsExactly(SegmentType.OUTBOUND, SegmentType.RETURN);

        assertThat(response.flights().get(0).seatNumber()).isEqualTo("14A");
        assertThat(response.flights().get(1).seatNumber()).isEqualTo("15B");

        assertThat(response.flights().get(0).flightNumber()).isEqualTo("LO123");
        assertThat(response.flights().get(1).flightNumber()).isEqualTo("LO124");

        verify(reservationRepository).save(any(Reservation.class));
        verify(eventPublisher).publishEvent(any(ReservationCreatedEvent.class));
    }

    @Test
    void shouldPublishReservationCreatedEventWithBothFlightSegments() {
        Flight outboundFlight = createOutboundFlight();
        Flight returnFlight = createReturnFlight();

        CreateReservationRequest request = createRequest(
                1L, "14A", 2L, "15B"
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(outboundFlight));

        when(flightRepository.findById(2L))
                .thenReturn(Optional.of(returnFlight));

        when(passengerRepository.findByEmail("john.smith@example.com"))
                .thenReturn(Optional.of(passenger));

        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationResponse response =
                reservationService.createReservation(request);

        ArgumentCaptor<ReservationCreatedEvent> eventCaptor =
                ArgumentCaptor.forClass(ReservationCreatedEvent.class);

        verify(eventPublisher).publishEvent(eventCaptor.capture());

        ReservationCreatedEvent event = eventCaptor.getValue();

        assertThat(event.recipient()).isEqualTo("john.smith@example.com");
        assertThat(event.reservationNumber())
                .isEqualTo(response.reservationNumber());
        assertThat(event.passengerName()).isEqualTo("John Smith");
        assertThat(event.flightDetails()).hasSize(2);

        EmailFlightDetails outboundDetails = event.flightDetails().get(0);
        EmailFlightDetails returnDetails = event.flightDetails().get(1);

        assertThat(outboundDetails.flightNumber()).isEqualTo("LO123");
        assertThat(outboundDetails.seatNumber()).isEqualTo("14A");
        assertThat(outboundDetails.segmentType()).isEqualTo("OUTBOUND");

        assertThat(returnDetails.flightNumber()).isEqualTo("LO124");
        assertThat(returnDetails.seatNumber()).isEqualTo("15B");
        assertThat(returnDetails.segmentType()).isEqualTo("RETURN");
    }

    @Test
    void shouldNotCreateReservationWhenSeatIsAlreadyReserved() {
        Flight outboundFlight = createOutboundFlight();

        CreateReservationRequest request = createRequest(
                1L, "14A", null, null
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(outboundFlight));

        when(reservationFlightRepository
                .existsByFlight_IdAndSeatNumberAndActiveTrue(1L, "14A"))
                .thenReturn(true);

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(SeatAlreadyReservedException.class);

        verify(reservationRepository, never()).save(any(Reservation.class));
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void shouldNotCreateReservationWhenReturnSeatIsAlreadyReserved() {
        Flight outboundFlight = createOutboundFlight();
        Flight returnFlight = createReturnFlight();

        CreateReservationRequest request = createRequest(
                1L, "14A", 2L, "15B"
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(outboundFlight));

        when(flightRepository.findById(2L))
                .thenReturn(Optional.of(returnFlight));

        when(reservationFlightRepository
                .existsByFlight_IdAndSeatNumberAndActiveTrue(1L, "14A"))
                .thenReturn(false);

        when(reservationFlightRepository
                .existsByFlight_IdAndSeatNumberAndActiveTrue(2L, "15B"))
                .thenReturn(true);

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(SeatAlreadyReservedException.class);

        verify(reservationRepository, never()).save(any(Reservation.class));
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void shouldNotCreateReservationWhenFlightDoesNotExist() {
        CreateReservationRequest request = createRequest(
                1L, "14A", null, null
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(FlightNotFoundException.class);

        verify(reservationRepository, never()).save(any(Reservation.class));
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void shouldNotCreateReservationForCancelledFlight() {
        Flight outboundFlight = mockCancelledFlight();

        CreateReservationRequest request = createRequest(
                1L, "14A", null, null
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(outboundFlight));

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(FlightNotBookableException.class);

        verify(reservationRepository, never()).save(any(Reservation.class));
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void shouldNotCreateReservationWhenReturnFlightIsCancelled() {
        Flight outboundFlight = createOutboundFlight();
        Flight returnFlight = mockCancelledFlight();

        CreateReservationRequest request = createRequest(
                1L, "14A", 2L, "15B"
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(outboundFlight));

        when(flightRepository.findById(2L))
                .thenReturn(Optional.of(returnFlight));

        when(reservationFlightRepository
                .existsByFlight_IdAndSeatNumberAndActiveTrue(1L, "14A"))
                .thenReturn(false);

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(FlightNotBookableException.class);

        verify(reservationRepository, never()).save(any(Reservation.class));
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void shouldNotCreateReservationWhenReturnFlightDataIsIncomplete() {
        CreateReservationRequest request = createRequest(
                1L, "14A", 2L, null
        );

        assertThatThrownBy(() -> reservationService.createReservation(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must be provided together");

        verifyNoInteractions(flightRepository);
        verify(reservationRepository, never()).save(any(Reservation.class));
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void shouldGetReservationByNumber() {
        Reservation reservation = createReservationWithOutboundFlight();

        when(reservationRepository.findByReservationNumber("ABC12345"))
                .thenReturn(Optional.of(reservation));

        ReservationResponse response =
                reservationService.getReservationByNumber("abc12345");

        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(ReservationStatus.CONFIRMED);
        assertThat(response.passenger().email())
                .isEqualTo("john.smith@example.com");
        assertThat(response.flights()).hasSize(1);
    }

    @Test
    void shouldThrowExceptionWhenReservationDoesNotExist() {
        when(reservationRepository.findByReservationNumber("ABC12345"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                reservationService.getReservationByNumber("abc12345")
        )
                .isInstanceOf(ReservationNotFoundException.class);
    }

    @Test
    void shouldGetAllReservations() {
        Reservation reservation = createReservationWithOutboundFlight();

        when(reservationRepository.findAll())
                .thenReturn(List.of(reservation));

        List<ReservationResponse> responses =
                reservationService.getAllReservations();

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).passenger().email())
                .isEqualTo("john.smith@example.com");
    }

    @Test
    void shouldReturnEmptyListWhenNoReservationsExist() {
        when(reservationRepository.findAll())
                .thenReturn(List.of());

        List<ReservationResponse> responses =
                reservationService.getAllReservations();

        assertThat(responses).isEmpty();
    }

    @Test
    void shouldGetAvailableSeats() {
        Flight outboundFlight = createOutboundFlight();
        ReservationFlight occupiedSegment = mock(ReservationFlight.class);

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(outboundFlight));

        when(reservationFlightRepository
                .findAllByFlight_IdAndActiveTrue(1L))
                .thenReturn(List.of(occupiedSegment));

        when(occupiedSegment.getSeatNumber()).thenReturn("1A");

        List<String> availableSeats =
                reservationService.getAvailableSeats(1L);

        assertThat(availableSeats).doesNotContain("1A");
        assertThat(availableSeats).hasSize(179);
    }

    @Test
    void shouldChangeReservationSeat() {
        Reservation reservation = createReservationWithOutboundFlight();
        Long segmentId = reservation.getFlights().get(0).getId();

        when(reservationRepository.findByReservationNumber("ABC12345"))
                .thenReturn(Optional.of(reservation));

        when(reservationFlightRepository
                .existsByFlight_IdAndSeatNumberAndActiveTrueAndIdNot(
                        eq(1L),
                        eq("15A"),
                        eq(segmentId)
                ))
                .thenReturn(false);

        ReservationResponse response = reservationService.changeSeat(
                "ABC12345",
                SegmentType.OUTBOUND,
                "15A"
        );

        assertThat(response.flights().get(0).seatNumber())
                .isEqualTo("15A");
    }

    @Test
    void shouldNotChangeSeatWhenNewSeatIsAlreadyReserved() {
        Reservation reservation = createReservationWithOutboundFlight();
        Long segmentId = reservation.getFlights().get(0).getId();

        when(reservationRepository.findByReservationNumber("ABC12345"))
                .thenReturn(Optional.of(reservation));

        when(reservationFlightRepository
                .existsByFlight_IdAndSeatNumberAndActiveTrueAndIdNot(
                        eq(1L),
                        eq("15A"),
                        eq(segmentId)
                ))
                .thenReturn(true);

        assertThatThrownBy(() -> reservationService.changeSeat(
                "ABC12345",
                SegmentType.OUTBOUND,
                "15A"
        ))
                .isInstanceOf(SeatAlreadyReservedException.class);

        assertThat(reservation.getFlights().get(0).getSeatNumber())
                .isEqualTo("14A");
    }

    @Test
    void shouldNotChangeSeatWhenReservationIsCancelled() {
        Reservation reservation = createReservationWithOutboundFlight();
        reservation.cancel();

        when(reservationRepository.findByReservationNumber("ABC12345"))
                .thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.changeSeat(
                "ABC12345",
                SegmentType.OUTBOUND,
                "15A"
        ))
                .isInstanceOf(ReservationAlreadyCancelledException.class);
    }

    @Test
    void shouldNotChangeSeatWhenSegmentDoesNotExist() {
        Reservation reservation = createReservationWithOutboundFlight();

        when(reservationRepository.findByReservationNumber("ABC12345"))
                .thenReturn(Optional.of(reservation));

        assertThatThrownBy(() -> reservationService.changeSeat(
                "ABC12345",
                SegmentType.RETURN,
                "15A"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Segment does not exist in this reservation");
    }

    @Test
    void shouldCancelReservation() {
        Reservation reservation = createReservationWithOutboundFlight();

        when(reservationRepository.findByReservationNumber("ABC12345"))
                .thenReturn(Optional.of(reservation));

        reservationService.cancelReservation("ABC12345");

        assertThat(reservation.getStatus())
                .isEqualTo(ReservationStatus.CANCELLED);

        assertThat(reservation.getFlights().get(0).isActive())
                .isFalse();

        verify(eventPublisher).publishEvent(any(ReservationCancelledEvent.class));
    }

    @Test
    void shouldNotCancelAlreadyCancelledReservation() {
        Reservation reservation = createReservationWithOutboundFlight();
        reservation.cancel();

        when(reservationRepository.findByReservationNumber("ABC12345"))
                .thenReturn(Optional.of(reservation));

        assertThatThrownBy(() ->
                reservationService.cancelReservation("ABC12345")
        )
                .isInstanceOf(ReservationAlreadyCancelledException.class);

        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void shouldNotCancelReservationWhenFlightHasAlreadyDeparted() {
        Flight departedFlight = createFlight(
                1L,
                "LO123",
                "WAW",
                "LHR",
                LocalDateTime.now().minusDays(1),
                LocalDateTime.now().minusDays(1).plusHours(3)
        );

        Reservation reservation = new Reservation(passenger);
        reservation.addFlight(
                departedFlight,
                "14A",
                SegmentType.OUTBOUND
        );

        when(reservationRepository.findByReservationNumber("ABC12345"))
                .thenReturn(Optional.of(reservation));

        assertThatThrownBy(() ->
                reservationService.cancelReservation("ABC12345")
        )
                .isInstanceOf(FlightAlreadyDepartedException.class);

        assertThat(reservation.getStatus())
                .isEqualTo(ReservationStatus.CONFIRMED);

        verify(eventPublisher, never()).publishEvent(any());
    }

    private CreateReservationRequest createRequest(
            Long outboundFlightId,
            String outboundSeat,
            Long returnFlightId,
            String returnSeat
    ) {
        return new CreateReservationRequest(
                "John",
                "Smith",
                "john.smith@example.com",
                "+48123456789",
                outboundFlightId,
                outboundSeat,
                returnFlightId,
                returnSeat
        );
    }

    private Flight createOutboundFlight() {
        LocalDateTime departure = LocalDateTime.now().plusDays(10);

        return createFlight(
                1L,
                "LO123",
                "WAW",
                "LHR",
                departure,
                departure.plusHours(3)
        );
    }

    private Flight createReturnFlight() {
        LocalDateTime departure = LocalDateTime.now().plusDays(10).plusHours(5);

        return createFlight(
                2L,
                "LO124",
                "LHR",
                "WAW",
                departure,
                departure.plusHours(3)
        );
    }

    private Flight createFlight(
            Long id,
            String flightNumber,
            String departureAirport,
            String arrivalAirport,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime
    ) {
        Flight flight = mock(Flight.class);

        lenient().when(flight.getId()).thenReturn(id);
        lenient().when(flight.getFlightNumber()).thenReturn(flightNumber);
        lenient().when(flight.getDepartureAirport()).thenReturn(departureAirport);
        lenient().when(flight.getArrivalAirport()).thenReturn(arrivalAirport);
        lenient().when(flight.getDepartureTime()).thenReturn(departureTime);
        lenient().when(flight.getArrivalTime()).thenReturn(arrivalTime);
        lenient().when(flight.getStatus()).thenReturn(FlightStatus.SCHEDULED);

        return flight;
    }

    private Flight mockCancelledFlight() {
        Flight flight = mock(Flight.class);

        when(flight.getId()).thenReturn(1L);
        when(flight.getStatus()).thenReturn(FlightStatus.CANCELLED);

        return flight;
    }

    private Reservation createReservationWithOutboundFlight() {
        Reservation reservation = new Reservation(passenger);

        reservation.addFlight(
                createOutboundFlight(),
                "14A",
                SegmentType.OUTBOUND
        );

        return reservation;
    }
}