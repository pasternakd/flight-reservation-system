package com.flightreservation.flight_reservation_system.passenger;

import com.flightreservation.flight_reservation_system.passenger.dto.CreatePassengerRequest;
import com.flightreservation.flight_reservation_system.passenger.dto.PassengerResponse;
import com.flightreservation.flight_reservation_system.passenger.dto.UpdatePassengerRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/passengers")
@RequiredArgsConstructor
public class PassengerController {

    private final PassengerService passengerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PassengerResponse createPassenger(
            @Valid @RequestBody CreatePassengerRequest request
    ) {
        return passengerService.createPassenger(request);
    }

    @GetMapping("/{id}")
    public PassengerResponse getPassengerById(@PathVariable Long id) {
        return passengerService.getPassengerById(id);
    }

    @GetMapping
    public List<PassengerResponse> getAllPassengers() {
        return passengerService.getAllPassengers();
    }

    @PutMapping("/{id}")
    public PassengerResponse updatePassenger(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePassengerRequest request
    ) {
        return passengerService.updatePassenger(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePassenger(@PathVariable Long id) {
        passengerService.deletePassenger(id);
    }
}