package com.flightreservation.flight_reservation_system.email;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final SpringTemplateEngine templateEngine;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:}")
    private String mailFrom;

    public void sendReservationConfirmation(
            String recipient,
            String reservationNumber,
            String passengerName,
            List<EmailFlightDetails> flightDetails
    ) {
        sendReservationEmail(
                recipient,
                reservationNumber,
                passengerName,
                flightDetails,
                "reservation-confirmation",
                "Flight reservation confirmation",
                "Reservation confirmation",
                "Your reservation has been successfully confirmed."
        );
    }

    public void sendReservationCancellation(
            String recipient,
            String reservationNumber,
            String passengerName,
            List<EmailFlightDetails> flightDetails
    ) {
        sendReservationEmail(
                recipient,
                reservationNumber,
                passengerName,
                flightDetails,
                "reservation-cancellation",
                "Flight reservation cancellation",
                "Reservation cancellation",
                "Your reservation has been cancelled."
        );
    }

    private void sendReservationEmail(
            String recipient,
            String reservationNumber,
            String passengerName,
            List<EmailFlightDetails> flightDetails,
            String templateName,
            String subject,
            String emailType,
            String plainTextIntroduction
    ) {
        if (!mailEnabled) {
            log.info("Email sending is disabled. {} was not sent.", emailType);
            return;
        }

        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();

        if (mailSender == null) {
            log.error("Email sending is enabled, but SMTP is not configured.");
            return;
        }

        if (mailFrom == null || mailFrom.isBlank()) {
            log.error("Email sending is enabled, but sender address is not configured.");
            return;
        }

        try {
            Context context = new Context(Locale.ENGLISH);
            context.setVariable("reservationNumber", reservationNumber);
            context.setVariable("passengerName", passengerName);
            context.setVariable("flightDetails", flightDetails);

            String htmlContent = templateEngine.process(
                    "email/" + templateName,
                    context
            );

            String plainText = buildPlainText(
                    reservationNumber,
                    passengerName,
                    flightDetails,
                    plainTextIntroduction
            );

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    true,
                    "UTF-8"
            );

            helper.setFrom(mailFrom);
            helper.setTo(recipient);
            helper.setSubject(subject);
            helper.setText(plainText, htmlContent);

            mailSender.send(message);

            log.info("{} email sent for reservation: {}",
                    emailType, reservationNumber);

        } catch (Exception exception) {
            log.error("Failed to send {} email for reservation: {}",
                    emailType, reservationNumber, exception);
        }
    }

    private String buildPlainText(
            String reservationNumber,
            String passengerName,
            List<EmailFlightDetails> flightDetails,
            String plainTextIntroduction
    ) {
        StringBuilder content = new StringBuilder();

        content.append("Hello ")
                .append(passengerName)
                .append(",\n\n")
                .append(plainTextIntroduction)
                .append("\n\n")
                .append("Reservation number: ")
                .append(reservationNumber)
                .append("\n\nFlight details:\n");

        for (EmailFlightDetails flight : flightDetails) {
            content.append("\nFlight: ")
                    .append(flight.flightNumber())
                    .append("\nRoute: ")
                    .append(flight.departureAirport())
                    .append(" -> ")
                    .append(flight.arrivalAirport())
                    .append("\nDeparture: ")
                    .append(flight.departureTime())
                    .append("\nSeat: ")
                    .append(flight.seatNumber())
                    .append("\nSegment: ")
                    .append(flight.segmentType())
                    .append("\n");
        }

        content.append("\nFlight Reservation System");

        return content.toString();
    }
}