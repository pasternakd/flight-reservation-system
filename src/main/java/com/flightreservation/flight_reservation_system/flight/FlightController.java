package com.flightreservation.flight_reservation_system.flight;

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
public class FlightController {

    private final FlightService flightService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FlightResponse createFlight(
            @Valid @RequestBody CreateFlightRequest request
    ) {
        return flightService.createFlight(request);
    }

    @GetMapping("/{id}")
    public FlightResponse getFlightById(@PathVariable Long id) {
        return flightService.getFlightById(id);
    }

    @GetMapping
    public List<FlightResponse> getAllFlights() {
        return flightService.getAllFlights();
    }

    @PutMapping("/{id}")
    public FlightResponse updateFlight(
            @PathVariable Long id,
            @Valid @RequestBody UpdateFlightRequest request
    ) {
        return flightService.updateFlight(id, request);
    }

    @PatchMapping("/{id}/cancel")
    public FlightResponse cancelFlight(@PathVariable Long id) {
        return flightService.cancelFlight(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFlight(@PathVariable Long id) {
        flightService.deleteFlight(id);
    }

    @GetMapping("/search")
    public List<FlightResponse> searchFlights(
            @RequestParam String departureAirport,
            @RequestParam String arrivalAirport,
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
