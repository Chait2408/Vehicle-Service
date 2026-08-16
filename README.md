# Vehicle Service Management System

A full-stack vehicle service management application for tracking customers, vehicles, service offerings, and repair orders. The project combines an Angular frontend with a Spring Boot backend and MySQL database to deliver a complete workshop workflow for service centers.

## Overview

This application is designed for an automotive service business that needs to manage:

- Customer records
- Vehicle inventory and ownership details
- Standardized service types and pricing
- Service orders and work status tracking
- Dashboard summaries and recent activity

The solution supports a business workflow where a customer can own multiple vehicles, each vehicle can receive one or more service orders, and each order can include multiple service items with pricing and lifecycle tracking.

## Tech Stack

Frontend
- Angular 22
- TypeScript
- RxJS
- Standalone component architecture

Backend
- Java 21
- Spring Boot 3.4.1
- Spring Web
- Spring Data JPA
- Spring Validation
- MySQL Connector
- Lombok

Database
- MySQL 8+

## System Architecture

The project follows a standard client-server pattern:

- Angular frontend runs on port 4200
- Spring Boot API runs on port 8080
- MySQL stores the application data
- Backend exposes REST APIs consumed by the Angular app
- CORS is enabled for http://localhost:4200

High-level flow:

1. User interacts with the Angular UI
2. Angular sends HTTP requests to backend REST endpoints
3. Spring Boot validates the request and processes business logic
4. JPA persists changes in MySQL
5. The API returns structured JSON responses
6. Angular renders dashboards, lists, and detail views

## Features

### Dashboard

The dashboard provides operational visibility for the service center, including:

- Total number of customers
- Total number of vehicles
- Number of orders for today
- Monthly revenue summary
- Service order counts grouped by status
- Recent order activity

### Customer Management

Users can:

- Create a customer record
- View all customers with paging/search support
- View customer details
- Edit customer information
- Delete a customer if not restricted by business rules
- View all vehicles linked to a customer

Customer fields include:

- First name
- Last name
- Email
- Phone
- Address

### Vehicle Management

Users can:

- Add new vehicles
- View a list of all vehicles
- Search by metadata
- Update vehicle details
- Delete vehicles when allowed

Vehicle details include:

- Make
- Model
- Year
- License plate
- Color
- Associated customer

### Service Type Catalog

The service catalog defines reusable services and pricing. Each service type includes:

- Name
- Description
- Base price
- Estimated hours
- Active/inactive status

This makes it easy to configure the items available for service orders without retyping the work each time.

### Service Order Workflow

Service orders are the core of the operations flow. Each order includes:

- Associated vehicle
- Order date
- Notes
- One or more service items
- Order total
- Status lifecycle

Supported statuses:

- PENDING
- IN_PROGRESS
- COMPLETED
- DELIVERED
- CANCELLED

Status transition rules are enforced by the backend:

- PENDING -> IN_PROGRESS or CANCELLED
- IN_PROGRESS -> COMPLETED or CANCELLED
- COMPLETED -> DELIVERED or CANCELLED
- DELIVERED and CANCELLED are terminal states

The backend rejects invalid transitions and prevents deletion of orders that are not still in PENDING status.

## Project Structure

```text
Vehicle Service/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/vehicleservice/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── exception/
│   │   │   │   ├── mapper/
│   │   │   │   ├── repository/
│   │   │   │   └── service/
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
├── frontend/
│   ├── src/
│   ├── angular.json
│   ├── package.json
│   └── README.md
├── .gitignore
└── README.md
```

## Backend Modules

### Configuration

- `CorsConfig.java` enables cross-origin access from the Angular app
- `DataInitializer.java` seeds sample data for testing and demos

### Controllers

The backend exposes REST endpoints for:

- Customers
- Vehicles
- Service types
- Service orders
- Dashboard summary

### Entities

Main JPA entities:

- `Customer`
- `Vehicle`
- `ServiceType`
- `ServiceOrder`
- `ServiceItem`
- `OrderStatus`

These entities are mapped to relational tables using Hibernate and Spring Data JPA.

### Repository Layer

Repository interfaces are used for CRUD and custom queries such as:

- finding by customer or vehicle
- searching by string
- counting orders by status
- calculating monthly revenue
- fetching recent order records

### Service Layer

Business logic is implemented in the service layer, including:

- validation of order transitions
- ensuring service orders are only deleted in PENDING state
- recalculating total order amounts
- building nested service-item payloads from API requests

## Frontend Structure

The Angular app is organized by feature and domain:

- Dashboard feature
- Customers feature
- Vehicles feature
- Service types feature
- Service orders feature
- Shared UI components
- Core models and services

This modular structure keeps the app maintainable and makes it easy to extend with new screens or business workflows.

## API Endpoints

The backend exposes these main endpoints:

### Dashboard

- `GET /api/dashboard/summary`
  Returns dashboard summary values and recent orders

### Customers

- `GET /api/customers`
- `GET /api/customers/{id}`
- `GET /api/customers/{id}/vehicles`
- `POST /api/customers`
- `PUT /api/customers/{id}`
- `DELETE /api/customers/{id}`

### Vehicles

- `GET /api/vehicles`
- `GET /api/vehicles/{id}`
- `POST /api/vehicles`
- `PUT /api/vehicles/{id}`
- `DELETE /api/vehicles/{id}`

### Service Types

- `GET /api/service-types`
- `GET /api/service-types/active`
- `GET /api/service-types/{id}`
- `POST /api/service-types`
- `PUT /api/service-types/{id}`
- `DELETE /api/service-types/{id}`

### Service Orders

- `GET /api/service-orders`
- `GET /api/service-orders/{id}`
- `POST /api/service-orders`
- `PUT /api/service-orders/{id}`
- `PATCH /api/service-orders/{id}/status`
- `DELETE /api/service-orders/{id}`

## Sample Data

On application startup, the backend initializes demo data if the database is empty, including:

- Several customers
- Multiple vehicles across different owners
- Standard service types with price estimates
- Sample service orders with varied statuses

This makes it easy to explore the dashboard and workflows immediately after setup.

## Prerequisites

Before running the application, make sure you have:

- Java 21 or newer
- Maven 3.9+
- Node.js 20+
- npm 10+
- MySQL 8+
- Git

## Setup and Installation

### 1. Create the MySQL database

Create a database named:

```sql
CREATE DATABASE vehicle_service_db;
```

### 2. Configure backend database credentials

Update the backend datasource configuration in:

```text
backend/src/main/resources/application.properties
```

The file contains the JDBC URL, database username, and password. For example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/vehicle_service_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Start the backend

From the project root:

```bash
cd backend
mvn spring-boot:run
```

The backend will start on:

```text
http://localhost:8080
```

### 4. Install frontend dependencies

From the project root:

```bash
cd frontend
npm install
```

### 5. Launch the frontend

```bash
npm start
```

The Angular app will be available at:

```text
http://localhost:4200
```

## Development Notes

- The Angular app is configured to call the backend at http://localhost:8080/api
- Backend CORS is configured for http://localhost:4200
- Database schema is generated automatically with Hibernate using `ddl-auto=update`
- The project is currently designed for local development and demo usage
- There is no authentication or authorization layer in the current implementation

## Business Rules and Validations

The system includes validation and integrity logic:

- Email uniqueness is enforced at the entity level for customers
- License plate uniqueness is enforced for vehicles
- Service type names are unique
- Invalid status transitions are rejected
- Orders cannot be deleted once they are beyond the pending stage
- Service items are reconstructed and recalculated during updates

## Possible Extension Points

This project is a good base for a real workshop management system and can be extended with:

- Authentication and role-based access control
- Inventory management for spare parts
- PDF invoicing and printable service receipts
- Reporting and analytics exports
- Email and SMS notifications
- Audit logs and activity history
- Multi-location support
- Payment integration

## Suggested Usage Flow

A typical use case is:

1. Add customer info
2. Add one or more vehicles for that customer
3. Configure available services in the catalog
4. Create a service order for a vehicle
5. Add one or more service items to the order
6. Update the order status through the workflow
7. Review totals and dashboard metrics

## Summary

This project provides a practical, full-stack example of a vehicle service management application. It demonstrates both backend business logic and frontend CRUD workflows in a way that is easy to understand, extend, and run locally.

It is especially useful as a reference implementation for:

- Spring Boot REST APIs
- JPA entity modeling
- Angular feature-based application structure
- CRUD dashboard-driven business workflows
- Local full-stack development setup
