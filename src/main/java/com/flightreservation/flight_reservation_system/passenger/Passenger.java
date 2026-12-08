package com.flightreservation.flight_reservation_system.passenger;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Locale;
import java.util.regex.Pattern;

@Entity
@Table(name = "passengers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Passenger {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[0-9]{7,15}$");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    public Passenger(
            String firstName,
            String lastName,
            String email,
            String phoneNumber
    ) {
        applyDetails(firstName, lastName, email, phoneNumber);
    }

    private void applyDetails(
            String firstName,
            String lastName,
            String email,
            String phoneNumber
    ) {
        String normalizedFirstName = normalizeText(firstName);
        String normalizedLastName = normalizeText(lastName);
        String normalizedEmail = normalizeEmail(email);
        String normalizedPhoneNumber = normalizePhoneNumber(phoneNumber);

        if (normalizedFirstName == null
                || normalizedFirstName.isBlank()
                || normalizedFirstName.length() > 50) {
            throw new IllegalArgumentException(
                    "First name must contain between 1 and 50 characters"
            );
        }

        if (normalizedLastName == null
                || normalizedLastName.isBlank()
                || normalizedLastName.length() > 50) {
            throw new IllegalArgumentException(
                    "Last name must contain between 1 and 50 characters"
            );
        }

        if (normalizedEmail == null
                || normalizedEmail.length() > 254
                || !EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new IllegalArgumentException("Invalid email address");
        }

        if (normalizedPhoneNumber == null
                || !PHONE_PATTERN.matcher(normalizedPhoneNumber).matches()) {
            throw new IllegalArgumentException("Invalid phone number");
        }

        this.firstName = normalizedFirstName;
        this.lastName = normalizedLastName;
        this.email = normalizedEmail;
        this.phoneNumber = normalizedPhoneNumber;
    }

    public void update(
            String firstName,
            String lastName,
            String email,
            String phoneNumber
    ) {
        applyDetails(firstName, lastName, email, phoneNumber);
    }

    private static String normalizeText(String value) {
        return value == null ? null : value.trim();
    }

    private static String normalizeEmail(String value) {
        return value == null
                ? null
                : value.trim().toLowerCase(Locale.ROOT);
    }

    private static String normalizePhoneNumber(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.trim().replaceAll("[\\s()-]", "");

        return normalized.isEmpty() ? null : normalized;
    }
}