package com.flightreservation.flight_reservation_system.flight;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.flightreservation.flight_reservation_system.flight.dto.CreateFlightRequest;
import com.flightreservation.flight_reservation_system.flight.dto.FlightResponse;
import com.flightreservation.flight_reservation_system.flight.dto.UpdateFlightRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
@Tag(
        name = "Flights",
        description = "Operations for managing and searching flights"
)
public class FlightController {

    private final FlightService flightService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a flight",
            description = "Creates a new flight using the provided flight details."
    )
    public FlightResponse createFlight(
            @Valid @RequestBody CreateFlightRequest request
    ) {
        return flightService.createFlight(request);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get a flight by ID",
            description = "Returns details of a flight identified by its ID."
    )
    public FlightResponse getFlightById(
            @Parameter(description = "ID of the flight", example = "1")
            @PathVariable Long id
    ) {
        return flightService.getFlightById(id);
    }

    @GetMapping
    @Operation(
            summary = "Get all flights",
            description = "Returns a list of all flights."
    )
    public List<FlightResponse> getAllFlights() {
        return flightService.getAllFlights();
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a flight",
            description = "Updates the details of an existing flight."
    )
    public FlightResponse updateFlight(
            @Parameter(description = "ID of the flight to update", example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UpdateFlightRequest request
    ) {
        return flightService.updateFlight(id, request);
    }

    @PatchMapping("/{id}/cancel")
    @Operation(
            summary = "Cancel a flight",
            description = "Changes the status of a flight to CANCELLED."
    )
    public FlightResponse cancelFlight(
            @Parameter(description = "ID of the flight to cancel", example = "1")
            @PathVariable Long id
    ) {
        return flightService.cancelFlight(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a flight",
            description = "Permanently deletes a flight if it has no associated reservations."
    )
    public void deleteFlight(
            @Parameter(description = "ID of the flight to delete", example = "1")
            @PathVariable Long id
    ) {
        flightService.deleteFlight(id);
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search flights",
            description = "Searches for scheduled flights matching the departure airport, arrival airport and departure date."
    )
    public List<FlightResponse> searchFlights(
            @Parameter(description = "Departure airport IATA code", example = "WAW")
            @RequestParam String departureAirport,

            @Parameter(description = "Arrival airport IATA code", example = "LHR")
            @RequestParam String arrivalAirport,

            @Parameter(description = "Departure date in ISO format (yyyy-MM-dd)", example = "2027-06-15")
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate departureDate
    ) {
        return flightService.searchFlights(
                departureAirport,
                arrivalAirport,
                departureDate
        );
    }
}