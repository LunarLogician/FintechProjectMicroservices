# Card Service API

A Spring Boot REST API service for managing credit/debit cards with JWT-based authentication and role-based authorization.

## Features

- **Card Management**: Create, view, update, block, and freeze cards
- **Authentication**: JWT-based token authentication
- **Authorization**: Role-based access control (ADMIN and USER roles)
- **Account Association**: Cards are linked to specific user accounts
- **Security**: PIN management with validation
- **Scheduling**: Automated card status management
- **Reporting**: Admin-only reporting functionality

## API Endpoints

### Authentication
All endpoints require a valid JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

### Card Endpoints

#### 1. Get All Cards (ADMIN only)
```
GET /api/v1/cards
```
Returns a list of all cards in the system.

#### 2. Get Cards by Account ID
```
GET /api/v1/cards/{accountId}
```
- **ADMIN**: Can view any account's cards
- **USER**: Can only view their own account's cards

#### 3. Create New Card
```
POST /api/v1/cards
```
**Admin Card Creation for Other Users:**
- **ADMIN**: Can create cards for any user by including `userId` in request body
- **USER**: Can only create cards for themselves (userId from JWT token is always used)

**Request Body for ADMIN creating card for another user:**
```json
{
  "userId": 123,
  "accountId": 456,
  "type": "DEBIT",
  "cardpin": "123"
}
```

**Request Body for USER or ADMIN creating card for themselves:**
```json
{
  "accountId": 456,
  "type": "DEBIT", 
  "cardpin": "123"
}
```

**Security Notes:**
- If USER includes `userId` in request, it will be ignored for security
- ADMIN can omit `userId` to create card for themselves
- ADMIN can specify `userId` to create card for any user

#### 4. Search Cards
```

#### 5. Block Card (ADMIN only)
```
PUT /api/v1/cards/{cardId}/block
```
Permanently blocks a card.

#### 6. Update Card
```
PUT /api/v1/cards/{cardId}
```
Update card PIN or status.

**Request Body Examples:**
```json
// Change PIN
{
  "cardpin": "456"
}

// Change Status
{
  "cardstatus": "freeze"
}
```

**Validation Rules:**
- PIN must be exactly 3 digits
- Status must be either "freeze" or "active"
- Users can only update their own cards

#### 7. Generate Report (ADMIN only)
```
GET /api/v1/cards/report
```
Generates system reports.

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/example/Card_Service/
│   │       ├── CardServiceApplication.java
│   │       ├── SecurityConfig.java
│   │       ├── controllers/
│   │       │   ├── CardController.java
│   │       │   └── TestController.java
│   │       ├── models/
│   │       │   └── CardModel.java
│   │       ├── repositories/
│   │       │   └── CardRepo.java
│   │       └── services/
│   │           ├── AuthService.java
│   │           ├── CardService.java
│   │           ├── CardStatusScheduler.java
│   │           ├── JwtUtil.java
│   │           └── dtos/
│   │               ├── CardDTO.java
│   │               ├── CardListDTO.java
│   │               └── CreateCardDTO.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/
        └── com/example/Card_Service/
            └── CardServiceApplicationTests.java
```

## Technologies Used

- **Java**: Programming language
- **Spring Boot**: Application framework
- **Spring Security**: Authentication and authorization
- **JWT**: Token-based authentication
- **Maven**: Dependency management and build tool
- **JPA/Hibernate**: Data persistence (implied by repository pattern)

## Getting Started

### Prerequisites
- Java 11 or higher
- Maven 3.6+
- Database (configuration in application.properties)

### Running the Application

1. **Clone the repository**
2. **Navigate to project directory**
   ```bash
   cd Card_service_V2
   ```

3. **Build the project**
   ```bash
   ./mvnw clean install
   ```

4. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```

The application will start on the default port (usually 8080).

## Configuration

Configure your database and other settings in `src/main/resources/application.properties`.

## Security

- All endpoints require valid JWT authentication
- Role-based authorization (ADMIN/USER)
- PIN validation for card updates
- User can only access their own resources (except ADMIN)

## Error Responses

The API returns appropriate HTTP status codes:
- `200`: Success
- `400`: Bad Request (invalid data)
- `401`: Unauthorized (invalid/expired token)
- `403`: Forbidden (insufficient permissions)

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

[Add your license information here]
[Add your license information here]

## How to Start (Quick Guide)

1. **Prerequisites:**
   - Java 11 or higher
   - Maven 3.6+
   - Database (configured in `src/main/resources/application.properties`)

2. **Clone the repository:**
   ```bash
   git clone <your-repo-url>
   cd FInalVersionCardService-2
   ```

3. **Build the project:**
   ```bash
   ./mvnw clean install
   # or if mvnw is not present
   mvn clean install
   ```

4. **Run the application:**
   ```bash
   ./mvnw spring-boot:run
   # or
   mvn spring-boot:run
   ```

5. **Access the API:**
   - The application will start on [http://localhost:8080](http://localhost:8080) by default.
   - Use the endpoints as described above.

6. **Configuration:**
   - Edit `src/main/resources/application.properties` to set database, JWT, and auth service URLs as needed.

---
[Add your license information here]

## Authentication & Authorization Integration

### AuthServiceClient & Token Validation
The Card Service uses an `AuthServiceClient` class to validate JWT tokens by calling an external authentication service. This is done using Spring's `RestTemplate`.

#### How Token Validation Works
- The `validateTokenOnly(String token)` method in `AuthServiceClient` sends a POST request to the external auth service's `/validate-simple` endpoint.
- The JWT token is sent in the `Authorization` header as `Bearer <token>`.
- The response is mapped to a `TokenValidationResponse` object.
- If the auth service is unavailable or returns no response, a default invalid response is returned.

#### TokenValidationResponse Structure
The Card Service expects the following fields in the token validation response:
- `valid` (boolean)
- `message` (String)
- `role` (String)
- `userId` (Integer)
- `username` (String)
- `hasPermission` (boolean)

**Note:** The external auth service must return all these fields (even if some are null or default) for proper integration.

#### Example TokenValidationResponse (JSON)
```json
{
  "valid": true,
  "message": "Token is valid",
  "role": "ADMIN",
  "userId": 123,
  "username": "johndoe",
  "hasPermission": true
}
```

### RestTemplate Usage
- `RestTemplate` is configured as a Spring bean in `RestTemplateConfig`.
- It is injected into `AuthServiceClient` for making HTTP requests to the auth service.
- Example configuration:
  ```java
  @Configuration
  public class RestTemplateConfig {
      @Bean
      public RestTemplate restTemplate() {
          return new RestTemplate();
      }
  }
  ```

### External Auth Service URL Configuration
- The base URL for the auth service is set in `application.properties`:
  ```properties
  auth.service.base.url=http://localhost:8083/v1/auth
  ```
- This value is injected into `AuthServiceClient` using the `@Value` annotation.

### Integration Checklist
- Ensure the external auth service's `/validate-simple` endpoint returns all required fields in the response.
- Set the `auth.service.base.url` property in your configuration.
- The Card Service will handle errors gracefully if the auth service is unavailable.

---