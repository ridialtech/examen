# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Application Overview

This is a **rental property management system** built with Spring Boot. It manages buildings (immeubles), rental units (unités), tenants (locataires), contracts (contrats), and payments (paiements) for real estate rental business.

### Key Features
- Multi-role authentication (ADMIN, OWNER/PROPRIETAIRE, TENANT/LOCATAIRE)  
- Property portfolio management
- Lease contract management
- Payment tracking and financial reporting
- Web interface using Thymeleaf and Bootstrap
- PostgreSQL database with JPA/Hibernate

## Development Commands

### Running the Application
```bash
# Start in development mode
./mvnw spring-boot:run

# Build executable JAR
./mvnw clean package
java -jar target/diti4_examen_java-0.0.1-SNAPSHOT.jar
```

### Testing
```bash
# Run all tests
./mvnw test
```

### Database
- **Database**: PostgreSQL on `localhost:5432/immobilier`
- **Credentials**: `postgres`/`root`
- **Schema**: Auto-created via JPA (`spring.jpa.hibernate.ddl-auto=create-drop`)
- **Flyway**: Available but currently disabled in application.properties

## Architecture

### Core Domain Models
- **Immeuble**: Building entity with financial tracking (ROI, maintenance costs)
- **UniteLocation**: Rental units within buildings
- **Locataire**: Tenant information and documents
- **Contrat**: Lease contracts linking tenants to units
- **Paiement**: Payment records and tracking
- **Utilisateur**: User management with role-based access

### Package Structure
- `model/`: JPA entities and domain objects
- `repository/`: Spring Data JPA repositories  
- `service/` + `service/impl/`: Business logic layer
- `controller/`: REST APIs and MVC controllers (separate Web/API controllers)
- `config/`: Security, user initialization, and app configuration
- `templates/`: Thymeleaf views with Bootstrap styling

### Security Configuration
- Role-based access control via Spring Security
- BCrypt password encoding
- Form-based authentication with `/login` endpoint
- Default users created on startup:
  - ADMIN: admin@demo.com / password
  - OWNER: owner@demo.com / password  
  - TENANT: tenant@demo.com / password

### Key Technical Details
- **Main Class**: `org.example.diti4_examen_java.Diti4ExamenJavaApplication`
- **Java Version**: 17
- **Spring Boot**: 3.5.4
- **Entity Scanning**: Covers both `org.example.model` and `org.example.diti4_examen_java.model`
- **Mixed Architecture**: Some entities reference both legacy and new user models
- **PDF Generation**: iText library available for contract/report generation
- **Email**: Spring Mail configured for localhost:1025 (MailHog/testing)

## Default User Accounts
The application creates default accounts on startup for testing:
| Role | Email | Password |
|------|-------|----------|
| ADMIN | admin@demo.com | password |
| OWNER | owner@demo.com | password |
| TENANT | tenant@demo.com | password |