package com.flightreservation.flight_reservation_system.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI flightReservationOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Flight Reservation System API")
                        .version("1.0.0")
                        .description("""
                                REST API for managing flights, passengers and flight reservations.
                                Supports CRUD operations, seat availability checks and reservation management.
                                """));
    }
}