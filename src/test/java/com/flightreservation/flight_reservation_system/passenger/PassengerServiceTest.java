package com.flightreservation.flight_reservation_system.passenger;

import com.flightreservation.flight_reservation_system.passenger.dto.CreatePassengerRequest;
import com.flightreservation.flight_reservation_system.passenger.dto.PassengerResponse;
import com.flightreservation.flight_reservation_system.passenger.dto.UpdatePassengerRequest;
import com.flightreservation.flight_reservation_system.passenger.exception.PassengerAlreadyExistsException;
import com.flightreservation.flight_reservation_system.passenger.exception.PassengerHasReservationsException;
import com.flightreservation.flight_reservation_system.passenger.exception.PassengerNotFoundException;
import com.flightreservation.flight_reservation_system.reservation.ReservationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PassengerServiceTest {

    @Mock
    private PassengerRepository passengerRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private PassengerService passengerService;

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
    void shouldCreatePassenger() {
        CreatePassengerRequest request = new CreatePassengerRequest(
                "John",
                "Smith",
                "john.smith@example.com",
                "+48123456789"
        );

        when(passengerRepository.existsByEmail("john.smith@example.com"))
                .thenReturn(false);

        when(passengerRepository.save(any(Passenger.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PassengerResponse response = passengerService.createPassenger(request);

        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Smith");
        assertThat(response.email()).isEqualTo("john.smith@example.com");
        assertThat(response.phoneNumber()).isEqualTo("+48123456789");

        verify(passengerRepository).save(any(Passenger.class));
    }

    @Test
    void shouldNotCreatePassengerWithDuplicateEmail() {
        CreatePassengerRequest request = new CreatePassengerRequest(
                "John",
                "Smith",
                "john.smith@example.com",
                "+48123456789"
        );

        when(passengerRepository.existsByEmail("john.smith@example.com"))
                .thenReturn(true);

        assertThatThrownBy(() -> passengerService.createPassenger(request))
                .isInstanceOf(PassengerAlreadyExistsException.class);

        verify(passengerRepository, never()).save(any(Passenger.class));
    }

    @Test
    void shouldGetPassengerById() {
        when(passengerRepository.findById(1L))
                .thenReturn(Optional.of(passenger));

        PassengerResponse response = passengerService.getPassengerById(1L);

        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Smith");
        assertThat(response.email()).isEqualTo("john.smith@example.com");
        assertThat(response.phoneNumber()).isEqualTo("+48123456789");
    }

    @Test
    void shouldThrowExceptionWhenPassengerDoesNotExist() {
        when(passengerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> passengerService.getPassengerById(1L))
                .isInstanceOf(PassengerNotFoundException.class)
                .hasMessage("Passenger with ID 1 not found");
    }

    @Test
    void shouldGetAllPassengers() {
        Passenger secondPassenger = new Passenger(
                "Jane",
                "Doe",
                "jane.doe@example.com",
                "+48987654321"
        );

        when(passengerRepository.findAll())
                .thenReturn(List.of(passenger, secondPassenger));

        List<PassengerResponse> responses = passengerService.getAllPassengers();

        assertThat(responses).hasSize(2);
        assertThat(responses)
                .extracting(PassengerResponse::email)
                .containsExactly(
                        "john.smith@example.com",
                        "jane.doe@example.com"
                );
    }

    @Test
    void shouldReturnEmptyListWhenNoPassengersExist() {
        when(passengerRepository.findAll())
                .thenReturn(List.of());

        List<PassengerResponse> responses = passengerService.getAllPassengers();

        assertThat(responses).isEmpty();
    }

    @Test
    void shouldUpdatePassenger() {
        UpdatePassengerRequest request = new UpdatePassengerRequest(
                "John",
                "Brown",
                "john.brown@example.com",
                "+48111222333"
        );

        when(passengerRepository.findById(1L))
                .thenReturn(Optional.of(passenger));

        when(passengerRepository.existsByEmailAndIdNot(
                "john.brown@example.com",
                1L
        )).thenReturn(false);

        PassengerResponse response = passengerService.updatePassenger(1L, request);

        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Brown");
        assertThat(response.email()).isEqualTo("john.brown@example.com");
        assertThat(response.phoneNumber()).isEqualTo("+48111222333");

        verify(passengerRepository).existsByEmailAndIdNot(
                "john.brown@example.com",
                1L
        );
    }

    @Test
    void shouldNotUpdatePassengerWhenEmailBelongsToAnotherPassenger() {
        UpdatePassengerRequest request = new UpdatePassengerRequest(
                "John",
                "Brown",
                "jane.doe@example.com",
                "+48111222333"
        );

        when(passengerRepository.findById(1L))
                .thenReturn(Optional.of(passenger));

        when(passengerRepository.existsByEmailAndIdNot(
                "jane.doe@example.com",
                1L
        )).thenReturn(true);

        assertThatThrownBy(() -> passengerService.updatePassenger(1L, request))
                .isInstanceOf(PassengerAlreadyExistsException.class);

        assertThat(passenger.getEmail()).isEqualTo("john.smith@example.com");
        assertThat(passenger.getLastName()).isEqualTo("Smith");
    }

    @Test
    void shouldNotUpdatePassengerWhenItDoesNotExist() {
        UpdatePassengerRequest request = new UpdatePassengerRequest(
                "John",
                "Brown",
                "john.brown@example.com",
                "+48111222333"
        );

        when(passengerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> passengerService.updatePassenger(1L, request))
                .isInstanceOf(PassengerNotFoundException.class)
                .hasMessage("Passenger with ID 1 not found");
    }

    // DELETE PASSENGER

    @Test
    void shouldDeletePassengerWithoutReservations() {
        when(passengerRepository.findById(1L))
                .thenReturn(Optional.of(passenger));

        when(reservationRepository.existsByPassenger_Id(1L))
                .thenReturn(false);

        passengerService.deletePassenger(1L);

        verify(passengerRepository).delete(passenger);
    }

    @Test
    void shouldNotDeletePassengerWithReservations() {
        when(passengerRepository.findById(1L))
                .thenReturn(Optional.of(passenger));

        when(reservationRepository.existsByPassenger_Id(1L))
                .thenReturn(true);

        assertThatThrownBy(() -> passengerService.deletePassenger(1L))
                .isInstanceOf(PassengerHasReservationsException.class);

        verify(passengerRepository, never()).delete(any(Passenger.class));
    }

    @Test
    void shouldNotDeletePassengerWhenItDoesNotExist() {
        when(passengerRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> passengerService.deletePassenger(1L))
                .isInstanceOf(PassengerNotFoundException.class)
                .hasMessage("Passenger with ID 1 not found");

        verify(passengerRepository, never()).delete(any(Passenger.class));
    }
}