# Shift Scheduler Application

This is a simple web-based shift scheduler application for a 16x7 support team.
It's built using Java and Spring Boot.

## Features (Current Implementation)

- Automated weekly shift assignment for a team of 12.
- Differentiates weekday and weekend shifts.
- Assigns one member to a first shift (6:30 AM - 3:30 PM) on weekdays.
- Assigns other members to a general shift (10:30 AM - 7:30 PM) on weekdays.
- Assigns 4 members to weekend shifts (Saturday & Sunday, two shifts per day: 6:30 AM - 3:30 PM and 1:00 PM - 10:00 PM).
- Members working weekends receive Monday and Tuesday off.
- Basic fairness algorithm for weekend shift rotation (tracks weekend counts).
- Web interface to view the generated schedule for the current week.
- CSV export of the schedule.
- Placeholder notification system (logs to console).

## Prerequisites

- Java JDK 11 or higher
- Apache Maven 3.6.x or higher

## How to Build

To build the project and package it into a JAR file, run the following command from the project root directory:

```bash
mvn clean install
```

## How to Run

You can run the application using the Spring Boot Maven plugin:

```bash
mvn spring-boot:run
```

Alternatively, after building, you can run the packaged JAR file:

```bash
java -jar target/shift-scheduler-1.0-SNAPSHOT.jar
```
(Adjust the JAR filename based on the version in `pom.xml`)

## Accessing the Application

Once the application is running, you can access the shift schedule by navigating to:

[http://localhost:8080/schedule](http://localhost:8080/schedule)

From there, you can also export the schedule as a CSV file.

## Project Structure

- `src/main/java`: Contains the Java source code.
  - `com.example.shiftscheduler.model`: Data model classes.
  - `com.example.shiftscheduler.service`: Service interfaces and business logic.
  - `com.example.shiftscheduler.service.impl`: Service implementations.
  - `com.example.shiftscheduler.controller`: Spring MVC controllers.
  - `com.example.shiftscheduler.ShiftSchedulerApplication`: Main Spring Boot application class.
- `src/main/resources`: Contains application resources.
  - `templates`: HTML templates (Thymeleaf).
  - `application.properties`: Spring Boot configuration (currently empty/default).
- `src/test/java`: Contains unit and integration tests.
- `pom.xml`: Maven project configuration file.
