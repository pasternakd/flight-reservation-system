package com.flightreservation.flight_reservation_system.passenger;

import com.flightreservation.flight_reservation_system.passenger.dto.CreatePassengerRequest;
import com.flightreservation.flight_reservation_system.passenger.dto.PassengerResponse;
import com.flightreservation.flight_reservation_system.passenger.dto.UpdatePassengerRequest;
import com.flightreservation.flight_reservation_system.passenger.exception.PassengerAlreadyExistsException;
import com.flightreservation.flight_reservation_system.passenger.exception.PassengerNotFoundException;
import com.flightreservation.flight_reservation_system.reservation.ReservationRepository;
import com.flightreservation.flight_reservation_system.reservation.exception.PassengerHasReservationsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PassengerService {

    private final PassengerRepository passengerRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public PassengerResponse createPassenger(CreatePassengerRequest request) {
        Passenger passenger = new Passenger(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phoneNumber()
        );

        if (passengerRepository.existsByEmail(passenger.getEmail())) {
            throw new PassengerAlreadyExistsException(passenger.getEmail());
        }

        Passenger savedPassenger = passengerRepository.save(passenger);

        return mapToResponse(savedPassenger);
    }

    public PassengerResponse getPassengerById(Long id) {
        return mapToResponse(findPassengerById(id));
    }

    public List<PassengerResponse> getAllPassengers() {
        return passengerRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public PassengerResponse updatePassenger(
            Long id,
            UpdatePassengerRequest request
    ) {
        Passenger passenger = findPassengerById(id);

        Passenger updatedPassenger = new Passenger(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phoneNumber()
        );

        if (passengerRepository.existsByEmailAndIdNot(
                updatedPassenger.getEmail(),
                id
        )) {
            throw new PassengerAlreadyExistsException(
                    updatedPassenger.getEmail()
            );
        }

        passenger.update(
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phoneNumber()
        );

        return mapToResponse(passenger);
    }

    @Transactional
    public void deletePassenger(Long id) {
        Passenger passenger = findPassengerById(id);

        if (reservationRepository.existsByPassenger_Id(id)) {
            throw new PassengerHasReservationsException(id);
        }

        passengerRepository.delete(passenger);
    }

    private Passenger findPassengerById(Long id) {
        return passengerRepository.findById(id)
                .orElseThrow(() -> new PassengerNotFoundException(id));
    }

    private PassengerResponse mapToResponse(Passenger passenger) {
        return new PassengerResponse(
                passenger.getId(),
                passenger.getFirstName(),
                passenger.getLastName(),
                passenger.getEmail(),
                passenger.getPhoneNumber()
        );
    }
}