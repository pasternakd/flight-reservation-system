# Flight Reservation System

## Project Overview

Flight Reservation System is a RESTful web application developed in Java using Spring Boot. It provides functionality for managing flights, passengers, and flight reservations.

Users can create, retrieve, update, and delete flights and passengers, as well as create and manage flight reservations. The system also supports seat availability checks, reservation cancellation, and optional email notifications.

The application follows a modular monolith architecture, uses PostgreSQL for data persistence, and is containerized with Docker. Interactive API documentation is provided through Swagger UI.

## Features

- **Flight Management** – create, retrieve, update, search, cancel, and delete flights.
- **Passenger Management** – create, retrieve, update, and delete passenger records.
- **Reservation Management** – create, retrieve, cancel, and manage flight reservations.
- **Seat Availability** – check available seats and prevent assigning an already reserved seat.
- **One-way and Round-trip Reservations** – support for reservations containing outbound and optional return flight segments.
- **Email Notifications** – optional email confirmation after reservation creation and notification after cancellation.
- **Input Validation and Error Handling** – request validation and centralized handling of application errors.
- **API Documentation** – interactive REST API documentation provided by Swagger UI.

## Technologies

The project is built using the following technologies:

- **Java 21** – programming language
- **Spring Boot 4.2.0** – application framework
- **Spring Data JPA** – database access and persistence
- **Hibernate** – ORM implementation
- **PostgreSQL 18** – relational database
- **Gradle 9.9.3** – build automation and dependency management
- **Docker** – application containerization
- **Docker Compose** – multi-container application management
- **Spring Boot Validation** – request data validation
- **Spring Boot Mail** – email notifications
- **Thymeleaf** – email templates
- **Springdoc OpenAPI** – API documentation and Swagger UI
- **JUnit 5 and Mockito** – automated testing

## Configuration

The application uses environment variables for database and email configuration.

Before starting the application, create a `.env` file in the project root directory by copying the provided `.env.example` file.

### Environment Variables

The following variables are used to configure the application:

**Database configuration:**

- `POSTGRES_DB` – PostgreSQL database name
- `POSTGRES_USER` – PostgreSQL username
- `POSTGRES_PASSWORD` – PostgreSQL password

**Email configuration:**

- `MAIL_ENABLED` – enables or disables email notifications
- `MAIL_HOST` – SMTP server address
- `MAIL_PORT` – SMTP server port
- `MAIL_USERNAME` – SMTP authentication username
- `MAIL_PASSWORD` – SMTP authentication password
- `MAIL_FROM` – sender email address

### Email Configuration (Optional)

Email notifications are optional. The application works without SMTP configuration, but email notifications will not be sent.

To enable email notifications, configure the following variables in your `.env` file.

Example configuration using Gmail:

```dotenv
MAIL_ENABLED=true
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-google-app-password
MAIL_FROM=your-email@gmail.com
```

For Gmail, use a Google App Password instead of your regular account password.

When email notifications are not required, leave `MAIL_ENABLED=false`.

## Getting Started

### Prerequisites

Before running the application, make sure you have installed:

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (includes Docker Compose)

### Installation and Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/pasternakd/flight-reservation-system.git
   cd flight-reservation-system
   ```

2. Create a `.env` file in the project root directory by copying the provided `.env.example` file.

3. Start the application:

   ```bash
   docker compose up --build -d
   ```

After starting the application, the API documentation will be available at:

- **Swagger UI:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### Stopping the Application

To stop the application and database containers, run:

```bash
docker compose down
```

## API Documentation

The application provides interactive REST API documentation through Swagger UI, allowing users to explore and test available endpoints.

The documentation is available at:

- **Swagger UI:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **OpenAPI Specification:** [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

The API documentation covers the following modules:

- **Flights** – flight management and search operations.
- **Passengers** – passenger management operations.
- **Reservations** – reservation management and seat availability operations.

### Swagger UI

The interactive documentation allows users to explore and test the available API endpoints.

![Swagger UI](docs/images/swagger-ui.png)

### Trying the API

No sample data is preloaded. Before creating a reservation, create a passenger and at least one flight using the corresponding API endpoints.

To create a one-way reservation, provide an existing passenger ID, outbound flight ID, and seat number.

Example request:

```json
{
  "passengerId": 1,
  "outboundFlightId": 1,
  "outboundSeatNumber": "12A"
}
```

For round-trip reservations, provide the return flight ID and seat number as well.

## Email Notifications

The application supports optional email notifications for reservation events.

- **Reservation Confirmation** – sent after a reservation is successfully created.
- **Reservation Cancellation** – sent after a reservation is cancelled.

Email notifications are disabled by default and can be enabled by configuring an SMTP server.

For configuration details, see the [Configuration](#configuration) section.

### Reservation Confirmation

Example of an email sent after a reservation is successfully created.

![Reservation Confirmation Email](docs/images/reservation-confirmation-email.png)

### Reservation Cancellation

Example of an email sent after a reservation is cancelled.

![Reservation Cancellation Email](docs/images/reservation-cancellation-email.png)

## Architecture

The application follows a **modular monolith** architecture with a package-by-feature structure. Each main business area is organized into a separate module:

- `flight` – flight management and search.
- `passenger` – passenger management.
- `reservation` – reservation management and seat allocation.
- `email` – email notifications.
- `config` – application configuration.

The `flight`, `passenger`, and `reservation` modules organize their code into controllers, services, repositories, entities, and DTOs. The `email` module handles email notifications, while `config` contains application configuration.

### Design Decisions

- **Entity Encapsulation** – entities contain their own validation rules and state-changing operations, keeping their internal state consistent.
- **Service Layer** – coordinates application use cases, transaction management, and interactions between domain entities and repositories.
- **DTOs** – separate the API layer from the persistence model.
- **Spring Data JPA** – handles database access.
- **Reservation Segments** – represent outbound and return flights separately, allowing each flight segment to have its own seat assignment.
- **Seat Availability** – uses a fixed seat layout of 180 seats per flight, with seat availability tracked independently for each flight based on its active reservations.
- **Flight Cancellation** – changes the flight status to `CANCELLED` instead of physically deleting the flight.

## Project Structure

The project follows a package-by-feature structure:

```text
flight-reservation-system/
├── docker/
│   └── postgres/
│       └── init-test-db.sh
├── docs/
│   └── images/
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── src/
│   ├── main/
│   │   ├── java/com/flightreservation/flight_reservation_system/
│   │   │   ├── config/
│   │   │   ├── email/
│   │   │   ├── exception/
│   │   │   ├── flight/
│   │   │   ├── passenger/
│   │   │   └── reservation/
│   │   └── resources/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
│       └── java/com/flightreservation/flight_reservation_system/
│           ├── flight/
│           ├── passenger/
│           └── reservation/
├── .dockerignore
├── .env.example
├── .gitignore
├── build.gradle
├── docker-compose.yml
├── Dockerfile
├── Dockerfile.test
├── gradlew
└── settings.gradle
```

## Testing

The project includes automated unit tests written with **JUnit 5** and **Mockito**.

Tests cover the main business logic, including:

- Flight management and validation.
- Passenger management and validation.
- Reservation creation, cancellation, and seat allocation.
- Domain entity behavior and state transitions.

Tests are executed in a separate Docker test container.

### Running Tests

To execute the automated tests in a separate Docker test environment, run:

```bash
docker compose run --build --rm tests
```

## Future Improvements

Potential areas for further development include:

- **Authentication and Authorization** – secure access to the API with role-based permissions.
- **Aircraft and Seat Configuration** – support for different aircraft types and configurable seat layouts.
- **Time Zone Support** – use timezone-aware date and time handling for flight schedules.
- **Email Reliability** – asynchronous email processing with retry mechanisms.
- **Database-level Seat Constraints** – strengthen seat reservation consistency under concurrent requests.
