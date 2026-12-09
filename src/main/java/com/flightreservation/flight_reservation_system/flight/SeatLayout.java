package com.flightreservation.flight_reservation_system.flight;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
public final class SeatLayout {

    private static final int ROWS = 30;

    private static final List<String> SEAT_LETTERS =
            List.of("A", "B", "C", "D", "E", "F");

    private static final List<String> ALL_SEATS = buildAllSeats();

    private static final Set<String> VALID_SEATS =
            Set.copyOf(ALL_SEATS);

    public static String normalize(String seatNumber) {
        if (seatNumber == null || seatNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Seat number cannot be empty"
            );
        }

        return seatNumber.trim().toUpperCase(Locale.ROOT);
    }

    public static boolean isValid(String seatNumber) {
        return seatNumber != null
                && VALID_SEATS.contains(
                seatNumber.trim().toUpperCase(Locale.ROOT)
        );
    }

    public static String normalizeAndValidate(String seatNumber) {
        String normalized = normalize(seatNumber);

        if (!VALID_SEATS.contains(normalized)) {
            throw new IllegalArgumentException(
                    "Invalid seat number: " + seatNumber
            );
        }

        return normalized;
    }

    public static List<String> allSeats() {
        return ALL_SEATS;
    }

    private static List<String> buildAllSeats() {
        List<String> seats = new ArrayList<>(
                ROWS * SEAT_LETTERS.size()
        );

        for (int row = 1; row <= ROWS; row++) {
            for (String letter : SEAT_LETTERS) {
                seats.add(row + letter);
            }
        }

        return List.copyOf(seats);
    }
}