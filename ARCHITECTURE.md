# Project Architecture

## Directory Structure

```
Assessment/
├── pom.xml
├── src/main/
│   ├── java/com/finance/
│   │   ├── FinanceBackendApplication.java
│   │   ├── config/ (3 files)
│   │   ├── controller/ (5 files)
│   │   ├── service/ (3 files)
│   │   ├── repository/ (3 files)
│   │   ├── entity/ (3 files)
│   │   ├── dto/ (6 files)
│   │   ├── exception/ (4 files)
│   │   └── security/ (1 file)
│   └── resources/
│       └── application.properties
└── Documentation files
```

## How It Works

### Request Flow

```
HTTP Request
    ↓
Controller (handles HTTP)
    ↓
Service (business logic)
    ↓
Repository (database access)
    ↓
Entity (database model)
    ↓
Database
```

### Example: Create a Financial Record

1. **Controller** receives POST request to `/api/records`
2. **Service** checks if user has permission (not a VIEWER)
3. **Service** validates the input (amount > 0, type is valid, etc)
4. **Repository** saves to database
5. **Controller** returns 201 Created with record details

## Components

### Controllers (API Layer)

Handle HTTP requests and return responses.

- **AuthController** - Login endpoint
- **UserController** - User CRUD operations
- **FinancialRecordController** - Record CRUD and filtering
- **DashboardController** - Analytics endpoints
- **WelcomeController** - Root path `/` welcome message

### Services (Business Logic)

Where the actual logic happens. Check permissions, validate data, calculate totals, etc.

- **UserService**
  - Create/update/delete users
  - Check if user is admin
  - Enforce permission rules

- **FinancialRecordService**
  - Create/update/delete records
  - Check if user has permission to modify (not VIEWER)
  - Soft delete records
  - Filter by category, type, date range

- **DashboardService**
  - Calculate totals (income, expense, balance)
  - Count records
  - Check permissions (ANALYST+ only)

### Repositories (Data Access)

Connect to the database. Handle queries.

- **UserRepository** - Find users by username/email
- **RoleRepository** - Look up roles by name
- **FinancialRecordRepository** - Complex queries:
  - Find records by user + type/category/date
  - Calculate totals (SUM queries)
  - Count records

### Entities (Database Models)

What data gets stored.

- **Role** - ADMIN, ANALYST, VIEWER with descriptions
- **User** - username, email, password (encrypted), role, status
- **FinancialRecord** - amount, type, category, date, notes, user reference

Foreign key relationships:
- User → Role (many-to-one)
- FinancialRecord → User (many-to-one)

### DTOs (Data Transfer Objects)

Request and response objects. Keep API contracts separate from internal models.

- **UserDTO** - with nested CreateUserRequest, UpdateUserRequest
- **RecordDTO** - with nested CreateRecordRequest, UpdateRecordRequest
- **DashboardDTO** - analytics response
- **AuthRequest/AuthResponse** - login
- **ErrorResponse** - error format

### Config Classes

Setup and configuration.

- **SecurityConfig** - Spring Security setup, password encoder, authentication
- **WebSecurityConfig** - HTTP security rules, which endpoints need auth
- **DataInitializer** - Creates default roles and users on startup

### Exception Handling

**GlobalExceptionHandler** catches all exceptions and returns consistent error responses.

Custom exceptions:
- **ResourceNotFoundException** (404)
- **UnauthorizedException** (403)
- **DuplicateResourceException** (409)

### Security

**SecurityUtil** helper methods:
- `getCurrentUser()` - Get logged-in user
- `checkAdminAccess()` - Ensure user is admin
- `checkUserOwnership()` - Ensure user owns this resource
- `isAdmin()` - Check if admin
- `hasRole(role)` - Check specific role

## Database Schema

### ROLES Table
```
id (PK) | name (UNIQUE) | description
```

3 rows created on startup: ADMIN, ANALYST, VIEWER

### USERS Table
```
id (PK) | username (UNIQUE) | email (UNIQUE) | password | role_id (FK)
active | created_at | updated_at
```

3 default users: admin, analyst, viewer

### FINANCIAL_RECORDS Table
```
id (PK) | amount | type | category | date | notes
user_id (FK) | deleted | created_at | updated_at
```

Empty on startup. Created by users.

## How Permissions Work

### Services Check Permissions

In **UserService.createUser()**:
```java
securityUtil.checkAdminAccess();  // Throws exception if not admin
```

In **FinancialRecordService.createRecord()**:
```java
String userRole = getCurrentUser().getRole().getName();
if ("VIEWER".equals(userRole)) {
    throw new UnauthorizedException("Viewers cannot create records");
}
```

In **FinancialRecordService.getRecordById()**:
```java
securityUtil.checkUserOwnership(record.getUser());  // Ensure user owns record
```

### Web Security = Last Line of Defense

HTTP method-based rules in **WebSecurityConfig**:
```java
.requestMatchers("POST", "/api/users").hasRole("ADMIN")
.requestMatchers("/api/records/**").authenticated()
```

## Why This Structure?

**Controllers** - Handle HTTP boilerplate, validate request format

**Services** - Business rules live here, can be reused

**Repositories** - Database queries in one place, easy to change

**DTOs** - API contracts don't change if internals change

**SecurityUtil** - Reusable authorization checks

**GlobalExceptionHandler** - Errors formatted consistently

## Technologies Used

- **Spring Boot 3.2.0** - Web framework
- **JPA/Hibernate** - ORM, maps objects to database
- **Spring Security** - Authentication and authorization
- **H2** - In-memory database for testing
- **Lombok** - Reduces boilerplate (getters, setters, constructors)
- **Jakarta Validation** - Input validation annotations

## Data Flow Example

### Login Request

```
POST /api/auth/login
{ "username": "admin", "password": "admin123" }

↓ AuthController
- Parse JSON
- Get AuthenticationManager

↓ SecurityConfig
- AuthenticationManager authenticates against UserDetails
- UserDetailsService loads user from database
- BCrypt compares encrypted password

↓ AuthController
- Load user from UserRepository
- Build AuthResponse
- Return 200 OK

Response:
{
  "username": "admin",
  "role": "ADMIN",
  "message": "Login successful"
}
```

### Create Record Request

```
POST /api/records
Authorization: Basic analyst:analyst123
{
  "amount": 1500,
  "type": "INCOME",
  "category": "Freelance",
  "date": "2026-04-01"
}

↓ WebSecurityConfig
- Check Authorization header
- Decode credentials
- Verify user exists and is active

↓ FinancialRecordController
- Validate JSON structure
- Call recordService.createRecord()

↓ FinancialRecordService
- Check user is ANALYST or ADMIN (not VIEWER)
- Validate amount > 0
- Validate type is INCOME or EXPENSE
- Get current user from SecurityUtil
- Create FinancialRecord object
- Save via repository

↓ FinancialRecordRepository
- Execute SQL INSERT
- Return saved record with generated ID

↓ FinancialRecordController
- Return 201 Created with record details
```

## Important Files

| File | Purpose |
|------|---------|
| pom.xml | Dependencies and build config |
| application.properties | Database URL, logging level, etc |
| FinanceBackendApplication.java | @SpringBootApplication, main() entry point |
| DataInitializer.java | @Bean CommandLineRunner that runs on startup |
| SecurityConfig.java | Password encoder, UserDetailsService |
| WebSecurityConfig.java | HTTP security rules |
| GlobalExceptionHandler.java | Catches exceptions, formats responses |

## Design Decisions

**H2 in-memory database** - Simple, no setup needed. Can swap for PostgreSQL later.

**Soft deletes** - Mark records as deleted instead of removing. Keeps audit trail.

**Service-layer authorization** - More flexible than controller-level checks.

**DTOs everywhere** - Cleaner API, won't accidentally expose sensitive fields.

**BasicAuth** - Simple for prototype. Could add JWT later.

**BigDecimal for amounts** - Avoid floating-point money problems.

## Adding a New Feature

Example: Add a budget limit feature.

1. Add field to **FinancialRecord** entity
2. Add getter/setter (or use Lombok @Data)
3. Create migration or let Hibernate update schema
4. Add field to **RecordDTO**
5. Add validation in **FinancialRecordService.createRecord()**
6. Update **FinancialRecordRepository** with new queries if needed
7. Add endpoint to **FinancialRecordController**
8. Update **GlobalExceptionHandler** if new error type
9. Document in TESTING_GUIDE and API_REFERENCE

## Things to Improve

- Add JWT instead of Basic Auth
- Add pagination (repository extends PagingAndSortingRepository)
- Add search functionality
- Add database migration tool (Flyway)
- Add automated tests
- Add Swagger/OpenAPI docs
- Add proper file logging
- Add rate limiting

---

That's the structure. Pretty straightforward - separate concerns, handle errors consistently, check permissions everywhere.
