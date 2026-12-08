package com.flightreservation.flight_reservation_system.flight;

import com.flightreservation.flight_reservation_system.flight.dto.CreateFlightRequest;
import com.flightreservation.flight_reservation_system.flight.dto.FlightResponse;
import com.flightreservation.flight_reservation_system.flight.dto.UpdateFlightRequest;
import com.flightreservation.flight_reservation_system.flight.exception.FlightAlreadyExistsException;
import com.flightreservation.flight_reservation_system.flight.exception.FlightNotFoundException;
import com.flightreservation.flight_reservation_system.reservation.ReservationFlightRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private ReservationFlightRepository reservationFlightRepository;

    @InjectMocks
    private FlightService flightService;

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

    // CREATE FLIGHT

    @Test
    void shouldCreateFlight() {
        CreateFlightRequest request = new CreateFlightRequest(
                "LO123",
                "WAW",
                "LHR",
                departureTime,
                arrivalTime
        );

        when(flightRepository.existsByFlightNumberAndDepartureTime(
                "LO123", departureTime
        )).thenReturn(false);

        when(flightRepository.save(any(Flight.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        FlightResponse response = flightService.createFlight(request);

        assertThat(response.flightNumber()).isEqualTo("LO123");
        assertThat(response.departureAirport()).isEqualTo("WAW");
        assertThat(response.arrivalAirport()).isEqualTo("LHR");
        assertThat(response.status()).isEqualTo(FlightStatus.SCHEDULED);

        verify(flightRepository).save(any(Flight.class));
    }

    @Test
    void shouldNotCreateDuplicateFlight() {
        CreateFlightRequest request = new CreateFlightRequest(
                "LO123",
                "WAW",
                "LHR",
                departureTime,
                arrivalTime
        );

        when(flightRepository.existsByFlightNumberAndDepartureTime(
                "LO123", departureTime
        )).thenReturn(true);

        assertThatThrownBy(() -> flightService.createFlight(request))
                .isInstanceOf(FlightAlreadyExistsException.class)
                .hasMessage(
                        "Flight with this number and departure time already exists"
                );

        verify(flightRepository, never()).save(any(Flight.class));
    }

    // GET FLIGHT BY ID

    @Test
    void shouldGetFlightById() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        FlightResponse response = flightService.getFlightById(1L);

        assertThat(response.flightNumber()).isEqualTo("LO123");
        assertThat(response.departureAirport()).isEqualTo("WAW");
        assertThat(response.arrivalAirport()).isEqualTo("LHR");
    }

    @Test
    void shouldThrowExceptionWhenFlightDoesNotExist() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> flightService.getFlightById(1L))
                .isInstanceOf(FlightNotFoundException.class)
                .hasMessage("Flight with ID 1 not found");
    }

    // GET ALL FLIGHTS

    @Test
    void shouldGetAllFlights() {
        Flight secondFlight = new Flight(
                "LH456",
                "FRA",
                "JFK",
                LocalDateTime.of(2027, 1, 11, 8, 0),
                LocalDateTime.of(2027, 1, 11, 16, 0)
        );

        when(flightRepository.findAll())
                .thenReturn(List.of(flight, secondFlight));

        List<FlightResponse> responses = flightService.getAllFlights();

        assertThat(responses).hasSize(2);
        assertThat(responses)
                .extracting(FlightResponse::flightNumber)
                .containsExactly("LO123", "LH456");
    }

    @Test
    void shouldReturnEmptyListWhenNoFlightsExist() {
        when(flightRepository.findAll()).thenReturn(List.of());

        List<FlightResponse> responses = flightService.getAllFlights();

        assertThat(responses).isEmpty();
    }

    // UPDATE FLIGHT

    @Test
    void shouldUpdateFlight() {
        UpdateFlightRequest request = new UpdateFlightRequest(
                "LO456",
                "KRK",
                "CDG",
                LocalDateTime.of(2027, 2, 15, 8, 0),
                LocalDateTime.of(2027, 2, 15, 11, 0)
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        when(flightRepository.existsByFlightNumberAndDepartureTimeAndIdNot(
                "LO456",
                request.departureTime(),
                1L
        )).thenReturn(false);

        FlightResponse response = flightService.updateFlight(1L, request);

        assertThat(response.flightNumber()).isEqualTo("LO456");
        assertThat(response.departureAirport()).isEqualTo("KRK");
        assertThat(response.arrivalAirport()).isEqualTo("CDG");
        assertThat(response.departureTime()).isEqualTo(request.departureTime());
    }

    @Test
    void shouldNotUpdateFlightWhenAnotherFlightHasSameNumberAndDepartureTime() {
        UpdateFlightRequest request = new UpdateFlightRequest(
                "LO123",
                "KRK",
                "CDG",
                departureTime,
                arrivalTime
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        when(flightRepository.existsByFlightNumberAndDepartureTimeAndIdNot(
                "LO123",
                departureTime,
                1L
        )).thenReturn(true);

        assertThatThrownBy(() -> flightService.updateFlight(1L, request))
                .isInstanceOf(FlightAlreadyExistsException.class)
                .hasMessage(
                        "Flight with this number and departure time already exists"
                );
    }

    @Test
    void shouldNotUpdateFlightWhenItDoesNotExist() {
        UpdateFlightRequest request = new UpdateFlightRequest(
                "LO456",
                "KRK",
                "CDG",
                departureTime,
                arrivalTime
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> flightService.updateFlight(1L, request))
                .isInstanceOf(FlightNotFoundException.class)
                .hasMessage("Flight with ID 1 not found");
    }

    @Test
    void shouldNotUpdateCancelledFlight() {
        flight.cancel();

        UpdateFlightRequest request = new UpdateFlightRequest(
                "LO456",
                "KRK",
                "CDG",
                departureTime,
                arrivalTime
        );

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        when(flightRepository.existsByFlightNumberAndDepartureTimeAndIdNot(
                "LO456",
                departureTime,
                1L
        )).thenReturn(false);

        assertThatThrownBy(() -> flightService.updateFlight(1L, request))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Cannot update a cancelled flight");
    }

    // CANCEL FLIGHT

    @Test
    void shouldCancelFlight() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        FlightResponse response = flightService.cancelFlight(1L);

        assertThat(response.status()).isEqualTo(FlightStatus.CANCELLED);
    }

    @Test
    void shouldNotCancelAlreadyCancelledFlight() {
        flight.cancel();

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        assertThatThrownBy(() -> flightService.cancelFlight(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Flight is already cancelled");
    }

    @Test
    void shouldNotCancelFlightWhenItDoesNotExist() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> flightService.cancelFlight(1L))
                .isInstanceOf(FlightNotFoundException.class)
                .hasMessage("Flight with ID 1 not found");
    }

    // DELETE FLIGHT

    @Test
    void shouldDeleteFlightWithoutReservations() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        when(reservationFlightRepository.existsByFlight_Id(1L))
                .thenReturn(false);

        flightService.deleteFlight(1L);

        verify(flightRepository).delete(flight);
    }

    @Test
    void shouldNotDeleteFlightWithReservationHistory() {
        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        when(reservationFlightRepository.existsByFlight_Id(1L))
                .thenReturn(true);

        assertThatThrownBy(() -> flightService.deleteFlight(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage(
                        "Cannot delete a flight that has reservation history"
                );

        verify(flightRepository, never()).delete(any(Flight.class));
    }

    // SEARCH FLIGHTS

    @Test
    void shouldSearchFlights() {
        LocalDate searchDate = LocalDate.of(2027, 1, 10);

        when(flightRepository
                .findByDepartureAirportAndArrivalAirportAndDepartureTimeGreaterThanEqualAndDepartureTimeLessThanAndStatusOrderByDepartureTimeAsc(
                        "WAW",
                        "LHR",
                        searchDate.atStartOfDay(),
                        searchDate.plusDays(1).atStartOfDay(),
                        FlightStatus.SCHEDULED
                )).thenReturn(List.of(flight));

        List<FlightResponse> responses = flightService.searchFlights(
                "WAW",
                "LHR",
                searchDate
        );

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).flightNumber()).isEqualTo("LO123");
    }

    @Test
    void shouldNormalizeAirportCodesWhenSearchingFlights() {
        LocalDate searchDate = LocalDate.of(2027, 1, 10);

        when(flightRepository
                .findByDepartureAirportAndArrivalAirportAndDepartureTimeGreaterThanEqualAndDepartureTimeLessThanAndStatusOrderByDepartureTimeAsc(
                        "WAW",
                        "LHR",
                        searchDate.atStartOfDay(),
                        searchDate.plusDays(1).atStartOfDay(),
                        FlightStatus.SCHEDULED
                )).thenReturn(List.of(flight));

        List<FlightResponse> responses = flightService.searchFlights(
                " waw ",
                " lhr ",
                searchDate
        );

        assertThat(responses).hasSize(1);
    }

    @Test
    void shouldReturnEmptyListWhenSearchHasNoResults() {
        LocalDate searchDate = LocalDate.of(2027, 1, 10);

        when(flightRepository
                .findByDepartureAirportAndArrivalAirportAndDepartureTimeGreaterThanEqualAndDepartureTimeLessThanAndStatusOrderByDepartureTimeAsc(
                        "WAW",
                        "LHR",
                        searchDate.atStartOfDay(),
                        searchDate.plusDays(1).atStartOfDay(),
                        FlightStatus.SCHEDULED
                )).thenReturn(List.of());

        List<FlightResponse> responses = flightService.searchFlights(
                "WAW",
                "LHR",
                searchDate
        );

        assertThat(responses).isEmpty();
    }

    @Test
    void shouldNotSearchFlightsWhenDepartureAirportIsEmpty() {
        assertThatThrownBy(() -> flightService.searchFlights(
                " ",
                "LHR",
                LocalDate.of(2027, 1, 10)
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Departure airport cannot be empty");
    }

    @Test
    void shouldNotSearchFlightsWhenArrivalAirportIsEmpty() {
        assertThatThrownBy(() -> flightService.searchFlights(
                "WAW",
                " ",
                LocalDate.of(2027, 1, 10)
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Arrival airport cannot be empty");
    }

    @Test
    void shouldNotSearchFlightsWhenDateIsNull() {
        assertThatThrownBy(() -> flightService.searchFlights(
                "WAW",
                "LHR",
                null
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Departure date cannot be null");
    }
}