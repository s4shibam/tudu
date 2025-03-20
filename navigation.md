# Tudu Navigation Guide

## 1. Project Overview

Tudu is a simple but production-structured Spring Boot backend for:

- JWT-based authentication
- Current user profile APIs
- Todo CRUD APIs scoped to the authenticated user

This project is intentionally small in business scope, but it uses real backend structure:

- `controller` for HTTP request handling
- `service` for business logic
- `repository` for database access
- `entity` for JPA models
- `dto` for request/response payloads
- `config` for security and JWT
- `exception` for centralized error handling

If you come from Express:

- Controller = route handler
- Service = business logic layer you may have written in separate modules
- Repository = ORM/data access layer, similar to Prisma/Sequelize query code
- Filter = middleware
- `SecurityContext` = request-scoped authenticated user store

## 2. Folder Structure Explanation

```text
tudu/
├── compose.yml
├── NAVIGATION.md
├── postman.json
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/s4shibam/tudu/
│   │   │       ├── TuduApplication.java
│   │   │       ├── config/
│   │   │       │   ├── JwtAuthenticationFilter.java
│   │   │       │   ├── JwtProperties.java
│   │   │       │   ├── JwtService.java
│   │   │       │   ├── RestAccessDeniedHandler.java
│   │   │       │   ├── RestAuthenticationEntryPoint.java
│   │   │       │   └── SecurityConfig.java
│   │   │       ├── controller/
│   │   │       │   ├── AuthController.java
│   │   │       │   ├── TodoController.java
│   │   │       │   └── UserController.java
│   │   │       ├── dto/
│   │   │       │   ├── auth/
│   │   │       │   ├── common/
│   │   │       │   ├── todo/
│   │   │       │   └── user/
│   │   │       ├── entity/
│   │   │       │   ├── User.java
│   │   │       │   ├── Todo.java
│   │   │       │   └── TodoStatus.java
│   │   │       ├── exception/
│   │   │       │   ├── BadRequestException.java
│   │   │       │   ├── ConflictException.java
│   │   │       │   ├── GlobalExceptionHandler.java
│   │   │       │   ├── ResourceNotFoundException.java
│   │   │       │   └── UnauthorizedException.java
│   │   │       ├── repository/
│   │   │       │   ├── UserRepository.java
│   │   │       │   └── TodoRepository.java
│   │   │       └── service/
│   │   │           ├── AuthService.java
│   │   │           ├── TodoService.java
│   │   │           └── UserService.java
│   │   └── resources/
│   │       └── application.yaml
│   └── test/
│       └── java/com/s4shibam/tudu/
│           └── TuduApplicationTests.java
└── mvnw
```

### What each main folder does

- `config`: security, JWT creation/validation, filter chain, and JSON responses for auth errors
- `controller`: receives HTTP requests and returns HTTP responses
- `dto`: defines the API contract; controllers never expose entities directly
- `entity`: database models used by JPA/Hibernate
- `exception`: custom exceptions plus a global exception handler
- `repository`: database query layer
- `service`: application/business logic

## 3. Step-by-Step Setup Instructions

### Prerequisites

- Java 21+
- Docker
- Maven Wrapper is already included, so you can use `./mvnw`

### Start PostgreSQL

```bash
docker compose -f compose.yml up -d
```

This starts PostgreSQL with:

- database: `tudu`
- username: `tudu`
- password: `tudu`
- port: `5432`

### Run the app

```bash
./mvnw spring-boot:run
```

### Default configuration

The app reads these values from `src/main/resources/application.yaml`:

- `DB_URL` default: `jdbc:postgresql://localhost:5432/tudu`
- `DB_USERNAME` default: `tudu`
- `DB_PASSWORD` default: `tudu`
- `JWT_SECRET` default: `change-this-secret-key-before-production-change-this-secret-key`
- `JWT_EXPIRATION_MS` default: `86400000`

Example with custom environment variables:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/tudu
export DB_USERNAME=tudu
export DB_PASSWORD=tudu
export JWT_SECRET=my-very-long-secret-key-for-local-dev
./mvnw spring-boot:run
```

### Run tests

```bash
./mvnw test
```

The test uses H2 in-memory DB so you do not need PostgreSQL running for tests.

## 4. How a Request Flows Through the System

At a high level, Spring handles requests like this:

1. HTTP request reaches Spring MVC / Spring Security.
2. Security filters run first.
3. If authentication passes, the request reaches a controller.
4. The controller calls a service.
5. The service calls a repository.
6. The repository uses JPA/Hibernate to talk to PostgreSQL.
7. The response DTO goes back up the chain and becomes JSON.

### Example: Create Todo

Request:

```http
POST /api/todos
Authorization: Bearer <token>
Content-Type: application/json
```

Flow:

1. `SecurityConfig` registers `JwtAuthenticationFilter`.
2. `JwtAuthenticationFilter` reads the `Authorization` header.
3. `JwtService` validates the token and extracts the email using the `jjwt` library.
4. `JwtAuthenticationFilter` loads the user by email from `UserRepository`.
5. Spring stores the authenticated email in the `SecurityContext`.
6. `TodoController#createTodo()` receives the request.
7. `TodoService#createTodo()` gets the current user from `UserService`.
8. `TodoRepository#save()` persists the entity.
9. `TodoResponse` is returned as JSON.

## 5. Authentication Flow

JWT flow is the most important thing to understand in this project.

### Register

`POST /api/auth/register`

- Request body is validated using annotations like `@NotBlank`, `@Email`, and `@Size`
- `AuthService` checks whether the email already exists
- Password is hashed with BCrypt before saving
- A JWT is generated and returned

### Login

`POST /api/auth/login`

- `AuthService` loads the user by email from `UserRepository`
- `PasswordEncoder.matches(...)` compares the raw password with the stored BCrypt hash
- On success, `JwtService` generates a token using the `jjwt` library

### Client request with token

The client sends:

```http
Authorization: Bearer <token>
```

### Filter step

`JwtAuthenticationFilter`:

- reads the header
- checks that it starts with `Bearer`
- validates the token signature and expiration through `JwtService`
- loads the user from `UserRepository`
- creates an authenticated Spring Security object containing the user's email
- stores it in `SecurityContextHolder`

### Protected controller

Now any secured endpoint can trust that the request is authenticated.

For example:

- `/api/users/me`
- `/api/todos`

If no valid token is present:

- `RestAuthenticationEntryPoint` returns `401`

If the user is authenticated but not allowed:

- `RestAccessDeniedHandler` returns `403`

## 6. How to Explore This Codebase

The following reading order is useful when navigating the codebase.

### Step 1: Start from controllers

Read:

- `AuthController`
- `UserController`
- `TodoController`

Purpose:

- Shows the API surface first
- Maps closely to Express route handlers

Look for:

- `@RestController`
- `@RequestMapping`
- `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`
- `@RequestBody`, `@PathVariable`, `@RequestParam`
- `@Valid`

### Step 2: Move to services

Read:

- `AuthService`
- `UserService`
- `TodoService`

Purpose:

- Contains application and business rules
- Handles password hashing, ownership checks, current-user lookup, filtering,
  and pagination

Look for:

- logging with SLF4J
- DTO-to-entity mapping
- ownership enforcement in `TodoService#getOwnedTodo`

### Step 3: Check repositories

Read:

- `UserRepository`
- `TodoRepository`

Purpose:

- Shows the data-access layer and query methods

Compare to Express:

- Similar to writing reusable Prisma model queries or Sequelize model methods

### Step 4: Understand entity mapping

Read:

- `User`
- `Todo`
- `TodoStatus`

Look for:

- `@Entity`
- `@Table`
- `@Id`
- `@GeneratedValue`
- `@ManyToOne`
- `@OneToMany`
- `@Enumerated`
- lifecycle hooks: `@PrePersist`, `@PreUpdate`

### Step 5: Understand security config

Read in this order:

1. `SecurityConfig`
2. `JwtAuthenticationFilter`
3. `JwtService`

Purpose:

- Covers the authentication and authorization flow
- Shows how JWT authentication is connected to Spring Security

## 7. Key Spring Boot Concepts Explained Simply

### Dependency Injection

Dependency Injection means Spring creates objects for you and wires them together.

Example:

- `AuthController` needs `AuthService`
- `AuthService` needs `UserRepository`, `PasswordEncoder`, `JwtService`

Instead of `new AuthService(...)` manually, Spring instantiates these objects and injects them through constructors.

Why this is useful:

- cleaner code
- easier testing
- clear dependencies
- fewer manual bootstrapping steps

### Annotations

Annotations are metadata that tell Spring how to treat a class or method.

Examples:

- `@SpringBootApplication`: app entry point and component scanning
- `@RestController`: return JSON responses
- `@Service`: business logic component
- `@Entity`: database-mapped class
- `@Configuration`: configuration class that defines beans
- `@Bean`: manually register an object in the Spring container
- `@Valid`: trigger bean validation

### Bean Lifecycle

A "bean" is just an object managed by Spring.

Basic lifecycle:

1. Spring starts the application context.
2. It scans for components like `@Service`, `@Controller`, `@Configuration`.
3. It creates those objects.
4. It injects dependencies.
5. The beans are reused while the application is running.

You rarely instantiate application services manually in Spring apps.

### JPA Basics

JPA is the Java persistence standard.
Hibernate is the implementation used here.

What happens:

- You define entities with annotations
- JPA maps them to tables
- Repositories give you CRUD access
- Hibernate generates SQL under the hood

Example:

- `Todo` entity maps to the `todos` table
- `TodoRepository#save(todo)` persists it
- `TodoRepository#findAll(...)` loads filtered data

## 8. API Documentation

Base URL:

```text
http://localhost:8000
```

### Auth APIs

#### Register User

`POST /api/auth/register`

Request:

```json
{
  "name": "Shibam",
  "email": "shibam@example.com",
  "password": "password123"
}
```

Success response: `201 Created`

```json
{
  "message": "User registered successfully",
  "data": {
    "accessToken": "jwt-token",
    "tokenType": "Bearer",
    "user": {
      "id": 1,
      "name": "Shibam",
      "email": "shibam@example.com"
    }
  }
}
```

#### Login User

`POST /api/auth/login`

Request:

```json
{
  "email": "shibam@example.com",
  "password": "password123"
}
```

Success response: `200 OK`

```json
{
  "message": "Login successful",
  "data": {
    "accessToken": "jwt-token",
    "tokenType": "Bearer",
    "user": {
      "id": 1,
      "name": "Shibam",
      "email": "shibam@example.com"
    }
  }
}
```

### User Profile API

#### Get Current User

`GET /api/users/me`

Headers:

```http
Authorization: Bearer <token>
```

Success response: `200 OK`

```json
{
  "message": "Current user profile fetched successfully",
  "data": {
    "id": 1,
    "name": "Shibam",
    "email": "shibam@example.com"
  }
}
```

### Todo APIs

#### Create Todo

`POST /api/todos`

Headers:

```http
Authorization: Bearer <token>
```

Request:

```json
{
  "title": "Learn Spring Security",
  "description": "Understand how the JWT filter works",
  "status": "PENDING"
}
```

Success response: `201 Created`

```json
{
  "message": "Todo created successfully",
  "data": {
    "id": 1,
    "title": "Learn Spring Security",
    "description": "Understand how the JWT filter works",
    "status": "PENDING",
    "createdAt": "2025-01-01T10:30:00Z",
    "updatedAt": "2025-01-01T10:30:00Z"
  }
}
```

#### Get All Todos

`GET /api/todos?page=1&size=10&status=PENDING&search=spring`

Query params:

- `page`: one-based page number
- `size`: page size, max 100
- `status`: optional enum filter
- `search`: optional case-insensitive search in title or description

Headers:

```http
Authorization: Bearer <token>
```

Example response:

```json
{
  "message": "Todos fetched successfully",
  "data": [
    {
      "id": 1,
      "title": "Learn Spring Security",
      "description": "Understand how the JWT filter works",
      "status": "PENDING",
      "createdAt": "2025-01-01T10:30:00Z",
      "updatedAt": "2025-01-01T10:30:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "size": 10,
    "totalElements": 1,
    "totalPages": 1,
    "hasNext": false,
    "hasPrevious": false
  }
}
```

#### Get Todo By ID

`GET /api/todos/{todoId}`

Only returns the todo if it belongs to the logged-in user.

Example response:

```json
{
  "message": "Todo fetched successfully",
  "data": {
    "id": 1,
    "title": "Learn Spring Security",
    "description": "Understand how the JWT filter works",
    "status": "PENDING",
    "createdAt": "2025-01-01T10:30:00Z",
    "updatedAt": "2025-01-01T10:30:00Z"
  }
}
```

#### Update Todo

`PUT /api/todos/{todoId}`

Request:

```json
{
  "title": "Learn Spring Security deeply",
  "description": "Update after reading the filter and security config",
  "status": "COMPLETED"
}
```

Example response:

```json
{
  "message": "Todo updated successfully",
  "data": {
    "id": 1,
    "title": "Learn Spring Security deeply",
    "description": "Update after reading the filter and security config",
    "status": "COMPLETED",
    "createdAt": "2025-01-01T10:30:00Z",
    "updatedAt": "2025-01-01T11:15:00Z"
  }
}
```

#### Delete Todo

`DELETE /api/todos/{todoId}`

Response:

```json
{
  "message": "Todo deleted successfully",
  "data": null
}
```

## 9. Error Handling

Errors are centralized in `GlobalExceptionHandler`.

Examples:

- validation errors -> `400`
- duplicate email -> `409`
- invalid credentials -> `401`
- missing/foreign todo -> `404`
- forbidden access -> `403`

Example error shape:

```json
{
  "message": "email: Email must be valid",
  "status": 400
}
```

## 10. File-by-File Quick Notes

- `TuduApplication.java`: app bootstrap
- `application.yaml`: datasource, JPA, logging, JWT config
- `SecurityConfig.java`: route protection and filter chain
- `JwtAuthenticationFilter.java`: Bearer token middleware
- `JwtService.java`: token generation and validation using `jjwt`
- `AuthService.java`: register/login logic
- `TodoService.java`: todo CRUD, filtering, pagination, ownership
- `GlobalExceptionHandler.java`: centralized JSON errors
- `compose.yml`: PostgreSQL local dev setup
- `postman.json`: ready-to-import API requests
