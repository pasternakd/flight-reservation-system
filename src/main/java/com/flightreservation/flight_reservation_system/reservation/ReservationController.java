package com.flightreservation.flight_reservation_system.reservation;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.flightreservation.flight_reservation_system.reservation.dto.CreateReservationRequest;
import com.flightreservation.flight_reservation_system.reservation.dto.ReservationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(
        name = "Reservations",
        description = "Operations for managing flight reservations and seat assignments"
)
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a reservation",
            description = "Creates a new reservation for an existing passenger identified by passengerId and assigns the selected flight seat. Checks seat availability before booking."
    )
    public ReservationResponse createReservation(
            @Valid @RequestBody CreateReservationRequest request
    ) {
        return reservationService.createReservation(request);
    }

    @GetMapping
    @Operation(
            summary = "Get all reservations",
            description = "Returns a list of all reservations."
    )
    public List<ReservationResponse> getAllReservations() {
        return reservationService.getAllReservations();
    }

    @GetMapping("/{reservationNumber}")
    @Operation(
            summary = "Get a reservation by number",
            description = "Returns details of a reservation identified by its reservation number."
    )
    public ReservationResponse getReservationByNumber(
            @Parameter(description = "Unique reservation number", example = "MEDYPJP5")
            @PathVariable String reservationNumber
    ) {
        return reservationService.getReservationByNumber(
                reservationNumber
        );
    }

    @GetMapping("/flights/{flightId}/seats")
    @Operation(
            summary = "Get available seats",
            description = "Returns all currently available seats for the specified flight."
    )
    public List<String> getAvailableSeats(
            @Parameter(description = "ID of the flight", example = "1")
            @PathVariable Long flightId
    ) {
        return reservationService.getAvailableSeats(flightId);
    }

    @PatchMapping("/{reservationNumber}/seat")
    @Operation(
            summary = "Change reservation seat",
            description = "Changes the assigned seat for the selected flight segment."
    )
    public ReservationResponse changeSeat(
            @Parameter(description = "Unique reservation number", example = "MEDYPJP5")
            @PathVariable String reservationNumber,

            @Parameter(description = "Flight segment to update", example = "OUTBOUND")
            @RequestParam SegmentType segmentType,

            @Parameter(description = "New seat number", example = "12A")
            @RequestParam String seatNumber
    ) {
        return reservationService.changeSeat(
                reservationNumber,
                segmentType,
                seatNumber
        );
    }

    @PatchMapping("/{reservationNumber}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Cancel a reservation",
            description = "Cancels an existing reservation and releases its assigned seats."
    )
    public void cancelReservation(
            @Parameter(description = "Unique reservation number", example = "MEDYPJP5")
            @PathVariable String reservationNumber
    ) {
        reservationService.cancelReservation(reservationNumber);
    }
}