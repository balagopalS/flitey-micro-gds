# Flitey Micro GDS

**An inspired airline reservation and distribution platform built with Java and Spring Boot.**

Flitey Micro GDS is a backend engineering project focused on modelling airline reservation workflows, flight distribution, inventory management, pricing, booking creation and post-booking servicing.

The project aims to simulate the core capabilities of an airline Passenger Service System (PSS) exposed through a simplified Global Distribution System (GDS) interface.

## Project Objectives

- Build a functional airline reservation and distribution backend.
- Model airline operational data, including flights, schedules, routes, fares and inventory.
- Implement flight availability and shopping APIs.
- Support booking creation, passenger management and ancillary sales.
- Implement transactional booking and servicing workflows.
- Explore inventory management, pricing, payment processing and booking modifications.

## Technology Stack

| Component | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.x |
| Build Tool | Maven |
| Database | PostgreSQL |
| Database Migrations | Flyway |
| ORM | Spring Data JPA / Hibernate |
| API | REST |
| Containerisation | Docker / Docker Compose |
| API Documentation | OpenAPI / Swagger |
| Testing | JUnit 5 / Testcontainers |

## Architecture

The project follows a modular backend architecture, with clearly separated domain responsibilities.

Planned functional modules:

- **Airline Operations:** Airports, routes, aircraft, flights and schedules.
- **Inventory Management:** Flight capacity and seat availability.
- **Flight Shopping:** Availability searches and flight offers.
- **Pricing:** Fare calculation, fare rules and bundle pricing.
- **Reservations:** Booking records, passengers, journeys and segments.
- **Ancillaries:** Baggage, meals, seats and Special Service Requests (SSRs).
- **Booking Servicing:** Booking retrieval, itinerary modifications and cancellations.
- **Payments:** Payment transactions, adjustments and refunds.

## Core Booking Model

The reservation structure is based on a PNR-centric model.

```text
Booking (PNR)
│
├── Journeys
│   ├── JourneyKey: 1
│   │   ├── Segment 1
│   │   ├── Segment 2
│   │   └── Segment 3
│   │
│   └── JourneyKey: 2
│       ├── Segment 1
│       └── Segment 2
│
└── Passengers
    ├── Passenger 1
    └── Passenger 2
```

Segments maintain passenger references and associated reservation details. Passenger records are maintained within the booking.

## Core Workflows

### 1. New Booking

1. Flight market availability.
2. Flight search and shopping.
3. Sell flight and fare bundle.
4. Add or update passenger details.
5. Add SSRs and ancillaries.
6. Create booking.
7. Process payment.
8. Commit booking and generate PNR.

### 2. Existing Booking Modification

The system uses a session-based servicing workflow.

1. Retrieve an existing booking using its PNR.
2. Open a servicing session.
3. Modify existing journeys and segments.
4. Sell replacement journeys.
5. Add, remove or modify ancillaries.
6. Recalculate itinerary pricing.
7. Calculate additional collection or refund.
8. Process payment where applicable.
9. Commit the servicing transaction.

Changes remain in a working session until committed. The previously committed booking remains the authoritative reservation state until the transaction succeeds.

## Development Status

**Status: Initial development**

Current focus:
- Project setup and configuration.
- PostgreSQL infrastructure.
- Flyway migration framework.
- Airline master data and reference datasets.

Subsequent milestones will introduce flight availability, shopping, pricing, reservations and booking servicing.

## Design Principles

- Domain-driven modular architecture.
- Explicit booking and servicing lifecycles.
- Database schema managed through Flyway.
- Transaction-safe booking modifications.
- Idempotent commit and payment operations.
- Auditability of booking changes.
- Clear separation between airline operational data and reservation data.

## Disclaimer

Flitey Micro GDS is an independent educational and portfolio project inspired by airline reservation system concepts. It is not affiliated with or endorsed any airline.

All airline names, schedules, passengers and booking data used in the project are fictional.
