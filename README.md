# Smart City Integrated Management System

A professional, enterprise-grade Spring Boot application designed for smart city governance and citizen services.

## Architecture

*   **Backend:** Java 17, Spring Boot 3.2.3+, Spring Security (JWT), Spring Data JPA, Lombok.
*   **Database:** MySQL Server (Database Name: `smartcity`)
*   **Frontend:** HTML5, CSS (Vanilla), Thymeleaf, Chart.js.

## Modules Included
*   **Admin Dashboard** - Professional control center for managing complaints, departmental tasks, and system users.
*   **Staff Dashboard** - Departmental task management and performance tracking.
*   **Citizen Dashboard** - Incident reporting, status tracking, and community rewards.

## Setup Instructions

1.  **Prerequisites:** 
    *   Java 17+ installed.
    *   MySQL Server running.
    *   Maven (or use the provided `./mvnw` wrapper).

2.  **Database Configuration:**
    The application is configured to create the `smartcity` database if it doesn't exist.
    For security, database credentials should be provided via environment variables:
    *   `DB_USERNAME` (Default: `root`)
    *   `DB_PASSWORD` (Default: `root`)

3.  **Run Application:**
    Navigate to the root directory and run:
    ```bash
    ./mvnw clean spring-boot:run
    ```

4.  **Initial Access:**
    The system automatically seeds the following users on startup:
    *   **Admin**: `admin` / `admin123`
    *   **Staff**: `staff` / `staff123`
    *   **Citizen**: `citizen` / `citizen123`

    Access the application at: [http://localhost:8080/](http://localhost:8080/)

## Professional Enhancements
*   **Type Safety**: All status and priority fields use Java Enums instead of raw strings.
*   **Boilerplate Reduction**: Uses Lombok for cleaner, more maintainable code.
*   **Config Separation**: Sensitive credentials and application settings are externalized.
*   **Clean Architecture**: Separation of concerns between Controllers, Services, and Repositories.
