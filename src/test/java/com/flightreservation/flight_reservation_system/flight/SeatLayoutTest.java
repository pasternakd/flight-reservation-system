package com.flightreservation.flight_reservation_system.flight;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SeatLayoutTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "1A",
            "15C",
            "30F"
    })
    void shouldAcceptValidSeatNumbers(String seatNumber) {
        assertThat(SeatLayout.isValid(seatNumber)).isTrue();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {
            "",
            " ",
            "0A",
            "01A",
            "31A",
            "A12",
            "12",
            "A",
            "12G"
    })
    void shouldRejectInvalidSeatNumbers(String seatNumber) {
        assertThat(SeatLayout.isValid(seatNumber)).isFalse();
    }

    @Test
    void shouldNormalizeSeatNumber() {
        assertThat(SeatLayout.normalize(" 12a "))
                .isEqualTo("12A");
    }

    @Test
    void shouldReturnAllSeats() {
        assertThat(SeatLayout.allSeats())
                .hasSize(180)
                .contains("1A", "1F", "15C", "30A", "30F")
                .doesNotHaveDuplicates();
    }

    @Test
    void shouldReturnOnlyValidSeats() {
        assertThat(SeatLayout.allSeats())
                .allMatch(SeatLayout::isValid);
    }

    @Test
    void shouldReturnImmutableSeatList() {
        assertThatThrownBy(() -> SeatLayout.allSeats().add("31A"))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldNormalizeAndValidateSeatNumber() {
        assertThat(SeatLayout.normalizeAndValidate(" 12a "))
                .isEqualTo("12A");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {
            "",
            " "
    })
    void shouldRejectNullOrBlankSeatNumberWhenNormalizing(String seatNumber) {
        assertThatThrownBy(() -> SeatLayout.normalize(seatNumber))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Seat number cannot be empty");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0A",
            "01A",
            "31A",
            "A12",
            "12",
            "A",
            "12G"
    })
    void shouldRejectInvalidSeatNumberWhenNormalizingAndValidating(
            String seatNumber
    ) {
        assertThatThrownBy(
                () -> SeatLayout.normalizeAndValidate(seatNumber)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid seat number");
    }
}