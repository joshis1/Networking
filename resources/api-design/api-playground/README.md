# API Playground — REST, Protobuf and gRPC

## Objective

Understand and compare modern API communication mechanisms
through a simple temperature conversion service.

This experiment builds upon my previous experience with
Linux RPC, rpcgen and XDR serialisation.

## Technology Stack

- Java 21
- Spring Boot
- Spring MVC
- Apache Tomcat
- Maven Wrapper

## Implementation Progress

- [x] Spring Boot application setup
- [x] REST API implementation
- [x] HTTP GET and query parameters
- [x] API versioning
- [x] Stateless API design
- [x] Controller discovery and request mapping
- [ ] Protocol Buffers serialisation
- [ ] gRPC server and client
- [ ] REST vs gRPC comparison

## REST API

Converts Celsius to Fahrenheit without persistent storage.

### Endpoint

GET /api/v1/temperatures/fahrenheit?celsius=20

### Expected Response

    68.0

## Architecture

    HTTP Client
        |
        v
    Embedded Tomcat
        |
        v
    DispatcherServlet
        |
        v
    TemperatureController
        |
        v
    Temperature Conversion

## Running the Application

Windows:

    .\mvnw.cmd spring-boot:run

Linux:

    bash mvnw spring-boot:run

The application listens on port 8080.

## Key Learnings

- REST endpoints can be designed without persistent state
  when the operation is a simple calculation.
- Spring Boot automatically discovers annotated components.
- RestController identifies a REST request handler.
- GetMapping maps HTTP GET requests to Java methods.
- RequestParam binds request parameters to method arguments.
- HTTP 404 can indicate a missing endpoint mapping even
  when the application server is running.

## Design Decisions

| Decision | Rationale |
|---|---|
| GET instead of POST | Read-only calculation |
| Stateless design | Avoid unnecessary storage |
| API versioning | Support future API evolution |
| Controller package | Separation of responsibilities |

## Next Steps

Implement the same conversion using Protocol Buffers
and gRPC to compare communication patterns, serialisation,
interface contracts and performance trade-offs.

## Learning Journal

### 6 December 2026

Implemented and successfully tested the REST endpoint.
Resolved an HTTP 404 by correcting the controller annotation.
