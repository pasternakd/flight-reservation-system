package com.flightreservation.flight_reservation_system.passenger;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(
        name = "Passengers",
        description = "Operations for managing passengers"
)
public class PassengerController {

    private final PassengerService passengerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a passenger",
            description = "Creates a new passenger using the provided personal details."
    )
    public PassengerResponse createPassenger(
            @Valid @RequestBody CreatePassengerRequest request
    ) {
        return passengerService.createPassenger(request);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get a passenger by ID",
            description = "Returns details of a passenger identified by their ID."
    )
    public PassengerResponse getPassengerById(
            @Parameter(description = "ID of the passenger", example = "1")
            @PathVariable Long id
    ) {
        return passengerService.getPassengerById(id);
    }

    @GetMapping
    @Operation(
            summary = "Get all passengers",
            description = "Returns a list of all registered passengers."
    )
    public List<PassengerResponse> getAllPassengers() {
        return passengerService.getAllPassengers();
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a passenger",
            description = "Updates the personal details of an existing passenger."
    )
    public PassengerResponse updatePassenger(
            @Parameter(description = "ID of the passenger to update", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UpdatePassengerRequest request
    ) {
        return passengerService.updatePassenger(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a passenger",
            description = "Permanently deletes a passenger if they have no associated reservations."
    )
    public void deletePassenger(
            @Parameter(description = "ID of the passenger to delete", example = "1")
            @PathVariable Long id
    ) {
        passengerService.deletePassenger(id);
    }
}