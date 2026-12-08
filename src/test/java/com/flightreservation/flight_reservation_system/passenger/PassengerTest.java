package com.flightreservation.flight_reservation_system.passenger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PassengerTest {

    private Passenger passenger;

    @BeforeEach
    void setUp() {
        passenger = new Passenger(
                "John",
                "Doe",
                "John.Doe@Example.com",
                "+48123456789"
        );
    }

    @Test
    void shouldCreatePassengerWithNormalizedValues() {
        Passenger newPassenger = new Passenger(
                " John ",
                " Doe ",
                " JOHN.DOE@EXAMPLE.COM ",
                " +48 123 456 789 "
        );

        assertThat(newPassenger.getFirstName()).isEqualTo("John");
        assertThat(newPassenger.getLastName()).isEqualTo("Doe");
        assertThat(newPassenger.getEmail())
                .isEqualTo("john.doe@example.com");
        assertThat(newPassenger.getPhoneNumber())
                .isEqualTo("+48123456789");
    }

    @Test
    void shouldUpdatePassengerDetails() {
        passenger.update(
                "Jane",
                "Smith",
                "JANE.SMITH@EXAMPLE.COM",
                "+48 987 654 321"
        );

        assertThat(passenger.getFirstName()).isEqualTo("Jane");
        assertThat(passenger.getLastName()).isEqualTo("Smith");
        assertThat(passenger.getEmail())
                .isEqualTo("jane.smith@example.com");
        assertThat(passenger.getPhoneNumber())
                .isEqualTo("+48987654321");
    }

    @Test
    void shouldNotModifyPassengerWhenUpdateContainsInvalidData() {
        assertThatThrownBy(() -> passenger.update(
                "Jane",
                "Smith",
                "invalid-email",
                "+48987654321"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid email address");

        assertOriginalPassengerDetails();
    }

    @Test
    void shouldNotModifyPassengerWhenUpdateContainsInvalidFirstName() {
        assertThatThrownBy(() -> passenger.update(
                " ",
                "Smith",
                "jane@example.com",
                "+48987654321"
        ))
                .isInstanceOf(IllegalArgumentException.class);

        assertOriginalPassengerDetails();
    }

    @Test
    void shouldNotModifyPassengerWhenUpdateContainsInvalidLastName() {
        assertThatThrownBy(() -> passenger.update(
                "Jane",
                null,
                "jane@example.com",
                "+48987654321"
        ))
                .isInstanceOf(IllegalArgumentException.class);

        assertOriginalPassengerDetails();
    }

    @Test
    void shouldNotModifyPassengerWhenUpdateContainsInvalidPhoneNumber() {
        assertThatThrownBy(() -> passenger.update(
                "Jane",
                "Smith",
                "jane@example.com",
                " "
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid phone number");

        assertOriginalPassengerDetails();
    }

    @Test
    void shouldRejectNullFirstName() {
        assertThatThrownBy(() -> new Passenger(
                null,
                "Doe",
                "john@example.com",
                "+48123456789"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "First name must contain between 1 and 50 characters"
                );
    }

    @Test
    void shouldRejectBlankFirstName() {
        assertThatThrownBy(() -> new Passenger(
                " ",
                "Doe",
                "john@example.com",
                "+48123456789"
        ))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectFirstNameLongerThanFiftyCharacters() {
        assertThatThrownBy(() -> new Passenger(
                "A".repeat(51),
                "Doe",
                "john@example.com",
                "+48123456789"
        ))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldAcceptFirstNameWithExactlyFiftyCharacters() {
        Passenger result = new Passenger(
                "A".repeat(50),
                "Doe",
                "john@example.com",
                "+48123456789"
        );

        assertThat(result.getFirstName()).hasSize(50);
    }

    @Test
    void shouldRejectNullLastName() {
        assertThatThrownBy(() -> new Passenger(
                "John",
                null,
                "john@example.com",
                "+48123456789"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(
                        "Last name must contain between 1 and 50 characters"
                );
    }

    @Test
    void shouldRejectBlankLastName() {
        assertThatThrownBy(() -> new Passenger(
                "John",
                " ",
                "john@example.com",
                "+48123456789"
        ))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectLastNameLongerThanFiftyCharacters() {
        assertThatThrownBy(() -> new Passenger(
                "John",
                "A".repeat(51),
                "john@example.com",
                "+48123456789"
        ))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldAcceptLastNameWithExactlyFiftyCharacters() {
        Passenger result = new Passenger(
                "John",
                "A".repeat(50),
                "john@example.com",
                "+48123456789"
        );

        assertThat(result.getLastName()).hasSize(50);
    }

    @Test
    void shouldRejectInvalidEmail() {
        assertThatThrownBy(() -> new Passenger(
                "John",
                "Doe",
                "invalid-email",
                "+48123456789"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid email address");
    }

    @Test
    void shouldRejectEmailLongerThan254Characters() {
        String email = "a".repeat(243) + "@example.com";

        assertThat(email).hasSize(255);

        assertThatThrownBy(() -> new Passenger(
                "John",
                "Doe",
                email,
                "+48123456789"
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid email address");
    }

    @Test
    void shouldAcceptEmailWithExactly254Characters() {
        String email = "a".repeat(242) + "@example.com";

        assertThat(email).hasSize(254);

        Passenger result = new Passenger(
                "John",
                "Doe",
                email,
                "+48123456789"
        );

        assertThat(result.getEmail()).isEqualTo(email);
    }

    @Test
    void shouldRejectBlankEmail() {
        assertThatThrownBy(() -> new Passenger(
                "John",
                "Doe",
                " ",
                "+48123456789"
        ))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullPhoneNumber() {
        assertThatThrownBy(() -> new Passenger(
                "John",
                "Doe",
                "john@example.com",
                null
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid phone number");
    }

    @Test
    void shouldRejectBlankPhoneNumber() {
        assertThatThrownBy(() -> new Passenger(
                "John",
                "Doe",
                "john@example.com",
                " "
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid phone number");
    }

    @Test
    void shouldRejectPhoneNumberWithMoreThanFifteenDigits() {
        assertThatThrownBy(() -> new Passenger(
                "John",
                "Doe",
                "john@example.com",
                "1".repeat(16)
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid phone number");
    }

    @Test
    void shouldAcceptPhoneNumberWithExactlyFifteenDigits() {
        Passenger result = new Passenger(
                "John",
                "Doe",
                "john@example.com",
                "+123456789012345"
        );

        assertThat(result.getPhoneNumber())
                .isEqualTo("+123456789012345");
    }

    @Test
    void shouldNormalizePhoneNumber() {
        Passenger result = new Passenger(
                "John",
                "Doe",
                "john@example.com",
                "+48 123-456-789"
        );

        assertThat(result.getPhoneNumber())
                .isEqualTo("+48123456789");
    }

    private void assertOriginalPassengerDetails() {
        assertThat(passenger.getFirstName()).isEqualTo("John");
        assertThat(passenger.getLastName()).isEqualTo("Doe");
        assertThat(passenger.getEmail())
                .isEqualTo("john.doe@example.com");
        assertThat(passenger.getPhoneNumber())
                .isEqualTo("+48123456789");
    }
}