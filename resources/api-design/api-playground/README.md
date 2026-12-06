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

## Environment Setup

### Prerequisites

- Java Development Kit (JDK) 21 LTS
- Apache Maven or Maven Wrapper
- Git
- VS Code or IntelliJ IDEA

### Windows

Install Eclipse Temurin JDK 21 and verify the installation:

    java -version
    javac -version

The Maven Wrapper is included in the project.
A standalone Maven installation is optional.

### Linux (RHEL / WSL2)

Install OpenJDK 21 and Apache Maven:

    sudo dnf install -y java-21-openjdk-devel maven

Verify the installation:

    java -version
    javac -version
    mvn -version

### Running the Application

Windows (PowerShell):

    .\mvnw.cmd spring-boot:run

Linux (RHEL / WSL2):

    bash mvnw spring-boot:run

Alternatively, using standalone Maven:

    mvn spring-boot:run

### Testing the API

    curl "http://localhost:8080/api/v1/temperatures/fahrenheit?celsius=20"

Expected response:

    68.0

### Environment Compatibility

The application uses Java 21 LTS and is designed to run
on both Windows and Linux (including WSL2).

The JDK vendor and patch version may differ between
environments.
