# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
./mvnw clean package

# Run the application (port 8080)
./mvnw spring-boot:run

# Run all tests
./mvnw test

# Run a specific test class
./mvnw test -Dtest=UserControllerWebLayerTest

# Run a specific test method
./mvnw test -Dtest=UserControllerWebLayerTest#testCreateUser_whenValidUserDetailsAreProvided_thenShouldReturnCreatedUser
```

## Architecture

Spring Boot 3.4.1 / Java 17 REST service for user management with JWT-based stateless authentication.

**Layer structure:**
- `ui/controllers/` — REST controllers; `UsersController` handles `POST /users` (create) and `GET /users` (paginated list)
- `ui/request/` / `ui/response/` — Request/response models with Bean Validation annotations
- `shared/UserDto` — Internal DTO passed between controller and service layers
- `service/` — `UsersService` interface + `UsersServiceImpl`; passwords are BCrypt-encoded before persistence
- `io/` — JPA `UserEntity` and `UsersRepository` (H2 in-memory database)
- `security/` — `WebSecurity` configures the filter chain; `AuthenticationFilter` handles login at `POST /users/login` and issues JWTs; `AuthorizationFilter` validates JWTs on subsequent requests

**Security rules (WebSecurity):**
- `POST /users` and `POST /users/login` are public; all other endpoints require a valid JWT in the `Authorization: Bearer <token>` header.
- JWT secret is in `SecurityConstants.TOKEN_SECRET` (not in properties).

**Testing approach:**
- Web layer tests use `@WebMvcTest` with `excludeAutoConfiguration = SecurityAutoConfiguration.class` and `@MockitoBean UsersService` — security is intentionally bypassed at this level.
- Integration tests use `@SpringBootTest(webEnvironment = DEFINED_PORT)` on port 8081 (overriding the default 8080 via `properties = {"server.port=8081"}`).
- ModelMapper is used throughout to convert between request models, DTOs, and entities — avoid direct field mapping.
