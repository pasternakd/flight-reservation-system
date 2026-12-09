package com.flightreservation.flight_reservation_system.reservation;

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
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse createReservation(
            @Valid @RequestBody CreateReservationRequest request
    ) {
        return reservationService.createReservation(request);
    }

    @GetMapping
    public List<ReservationResponse> getAllReservations() {
        return reservationService.getAllReservations();
    }

    @GetMapping("/{reservationNumber}")
    public ReservationResponse getReservationByNumber(
            @PathVariable String reservationNumber
    ) {
        return reservationService.getReservationByNumber(
                reservationNumber
        );
    }

    @GetMapping("/flights/{flightId}/seats")
    public List<String> getAvailableSeats(
            @PathVariable Long flightId
    ) {
        return reservationService.getAvailableSeats(flightId);
    }

    @PatchMapping("/{reservationNumber}/seat")
    public ReservationResponse changeSeat(
            @PathVariable String reservationNumber,
            @RequestParam SegmentType segmentType,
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
    public void cancelReservation(
            @PathVariable String reservationNumber
    ) {
        reservationService.cancelReservation(reservationNumber);
    }
}