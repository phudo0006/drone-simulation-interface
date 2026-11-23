# Drone Simulation Interface

A Java Swing desktop application developed as a team project for the Object-Oriented Programming in Java course. The application connects to a Drone Simulation REST API and provides a graphical interface for browsing drone models, individual drones, and drone dynamics.

> **Project type:** University team project  
> **Team:** Team 1  
> **Main technologies:** Java 24, Swing, Maven, REST API, Jackson, JUnit

## Project Overview

The Drone Simulation Interface retrieves information from a REST API and presents it through a desktop application. It is designed to help users inspect drone types, individual drone information, and recorded drone dynamics.

The application includes:

- **Drone catalog:** Browse drone records and drone-type information.
- **Drone dynamics:** View available flight-related information such as location, speed, battery level, and status.
- **Dashboard:** Display summary metrics derived from retrieved drone data.
- **Search and filtering:** Find drones by identifier and filter available records.
- **Reporting:** Generate and export summary reports as text files.
- **Connection settings:** Configure the API base URL and authentication token through the application interface.

## My Contribution

**Minh Phu Do — API & Backend Developer**

My responsibilities in this team project included:

- Implementing the API client used to communicate with the REST API.
- Handling API token authentication through the `Authorization` request header.
- Sending HTTP GET requests and processing HTTP response codes.
- Supporting paginated API retrieval.
- Handling API communication errors and defining custom API exceptions.

Relevant source files include:

- `src/main/java/com/team1/api/ApiClient.java`
- `src/main/java/com/team1/api/ApiException.java`
- `src/main/java/com/team1/api/Pagination.java`
- `src/main/java/com/team1/service/DroneService.java` (API retrieval and pagination integration; shared contribution is also documented in the source comments)

## Team Contributions

| Member | Role | Responsibilities |
|---|---|---|
| **Minh Phu Do** | API & Backend Developer | API client implementation, token authentication, HTTP GET requests, pagination handling, API error handling, and custom exception management |
| **Dinh Hoang Bach Nguyen** | Data Model & Logic Developer | Drone, DroneType, and DroneDynamics classes, JSON parsing, collections management, dashboard metrics calculation, and OOP architecture design |
| **Duc Thien Nguyen** | GUI & Documentation Developer | Java Swing user interface, settings panel, catalog panel, dashboard panel, dynamics panel, screenshots, milestone documentation, and project reports |

## Technologies

- **Java 24** — application language and target release configured in `pom.xml`.
- **Java Swing** — desktop user interface.
- **Maven** — dependency and build management.
- **REST API / HTTP GET** — communication with the Drone Simulation API.
- **Jackson** — JSON deserialization.
- **JUnit** — test framework dependency.
- **Git** — version control.

## Project Structure

```text
.
├── src/
│   ├── main/
│   │   ├── java/com/team1/
│   │   │   ├── api/          # API client, exceptions, pagination, JSON parser
│   │   │   ├── config/       # Local API connection settings
│   │   │   ├── gui/          # Swing application panels and main window
│   │   │   ├── model/        # Drone-related data models
│   │   │   ├── service/      # API integration, data management, metrics, reports
│   │   │   └── Main.java
│   │   └── resources/        # UI icons
│   └── test/                 # Test sources
├── docs/                     # Architecture diagram, milestones, final report, user manual
├── reports/                  # Generated report output area
├── screenshots/              # Application screenshots
├── pom.xml
├── .gitignore
└── README.md
```

## Getting Started

### Prerequisites

- JDK 24
- Apache Maven
- Access to the Drone Simulation REST API
- A valid API authentication token

### Build and test

From the project root, run:

```bash
mvn clean test
```

### Run the application

Open the project as a Maven project in an IDE such as IntelliJ IDEA, then run:

```text
com.team1.Main
```

On first launch, open **Settings** in the application and enter the API base URL and your own API token. Save the settings and use the connection test before accessing API-backed features.

The application defaults to the Drone Simulation API base URL configured in `SettingConfig`. A valid token is required for authenticated endpoints.

## Configuration and Security

API tokens are personal credentials and must not be committed to version control. Configure your own token through the application's Settings panel.

The application stores locally saved settings under:

```text
Team1/configSaved/config.properties
```

This local configuration directory is excluded by `.gitignore`. It is intentionally not included in this repository. The application creates the directory when settings are saved.

**Never upload a `config.properties` file containing a real API token.** If a token has already been pushed to a remote repository, revoke or rotate it with the API provider before continuing to use the project.

## Documentation

The `docs/` directory contains the architecture diagram, milestone reports, final report, and user manual prepared for the course project.

## AI Assistance Disclosure

ChatGPT (GPT) was used as a supplementary learning and troubleshooting assistant during parts of the project. It helped with discussing Java and REST API concepts, working through selected implementation questions, troubleshooting, and clarifying technical explanations. The team remained responsible for the project decisions, code integration, verification, and final deliverables. AI assistance was part of the development process; this project should not be interpreted as work completed without AI support.

## Acknowledgements

- Course instructor: Prof. Müller-Bady
- Frankfurt University of Applied Sciences (FRA-UAS)
- Vietnamese-German University (VGU)
