# Finance Backend

A Spring Boot backend API for managing financial records with user roles and access control. This is a straightforward implementation focused on solving the core requirements without overcomplicating things.

## What This Does

- Manages user accounts with different permission levels (admin, analyst, viewer)
- Stores and manages financial transactions (income/expenses)
- Provides simple analytics (totals, category breakdowns)
- Enforces access control based on user roles

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- JPA/Hibernate for database
- H2 in-memory database (easy to replace with PostgreSQL or MySQL)
- Spring Security for auth and permissions

## Quick Start

### Prerequisites
- Java 17+
- Maven

### Running the app

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run
```

App will be at `http://localhost:8080`

### Default Users
Three users are created automatically on startup:

| User | Password | Role |
|------|----------|------|
| admin | admin123 | ADMIN |
| analyst | analyst123 | ANALYST |
| viewer | viewer123 | VIEWER |

Use these to test different permission levels.

## Project Structure

```
src/main/java/com/finance/
├── FinanceBackendApplication.java      # Entry point
├── config/
│   ├── DataInitializer.java            # Creates default data on startup
│   ├── SecurityConfig.java             # Sets up Spring Security
│   └── WebSecurityConfig.java          # HTTP security rules
├── controller/
│   ├── AuthController.java             # Login endpoint
│   ├── UserController.java             # User management
│   ├── FinancialRecordController.java  # Record CRUD
│   └── DashboardController.java        # Analytics endpoints
├── service/
│   ├── UserService.java
│   ├── FinancialRecordService.java
│   └── DashboardService.java
├── entity/
│   ├── User.java
│   ├── Role.java
│   └── FinancialRecord.java
├── repository/
│   ├── UserRepository.java
│   ├── RoleRepository.java
│   └── FinancialRecordRepository.java
├── dto/                                # Request/response objects
├── exception/                          # Error handling
└── security/                           # Authorization utilities
```

## API Endpoints

### Auth
- `POST /api/auth/login` - Login
- `GET /api/auth/health` - Check if API is running

### Users (admin-only)
- `POST /api/users` - Create user
- `GET /api/users` - List all users
- `GET /api/users/{id}` - Get user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user
- `PUT /api/users/{id}/status` - Activate/deactivate user

### Records
- `POST /api/records` - Create (analyst+)
- `GET /api/records` - View own records
- `GET /api/records/{id}` - Get single record
- `GET /api/records/category/{name}` - Filter by category
- `GET /api/records/type/{INCOME|EXPENSE}` - Filter by type
- `GET /api/records/date-range?startDate=&endDate=` - Filter by dates
- `PUT /api/records/{id}` - Update (analyst+)
- `DELETE /api/records/{id}` - Delete (analyst+)

### Dashboard
- `GET /api/dashboard/summary` - Get totals (analyst+)
- `GET /api/dashboard/category-totals` - Category breakdown
- `GET /api/dashboard/monthly/{month}` - Monthly summary

## Roles & Permissions

### Viewer
- Can only view their own financial records
- Cannot create or modify anything
- Cannot see dashboard analytics

### Analyst
- Can view and manage their own records
- Can create, update, delete their transactions
- Can access dashboard analytics
- Cannot manage users

### Admin
- Full access to everything
- Can manage users and roles
- Can create/edit/delete any records
- Can access all analytics

## Example Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "analyst",
    "password": "analyst123"
  }'
```

## Example: Create a Record

```bash
curl -X POST http://localhost:8080/api/records \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz" \
  -d '{
    "amount": 1500.00,
    "type": "INCOME",
    "category": "Freelance",
    "date": "2026-04-01",
    "notes": "Project payment"
  }'
```

## Example: Get Dashboard Summary

```bash
curl -X GET http://localhost:8080/api/dashboard/summary \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz"
```

Response:
```json
{
  "totalIncome": 5000.00,
  "totalExpense": 350.00,
  "netBalance": 4650.00,
  "totalTransactions": 3,
  "activeRecordsCount": 3
}
```

## Database

Using H2 in-memory by default. This is fine for testing - data gets cleared when the app restarts.

To switch to PostgreSQL or MySQL, just update `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/finance
spring.datasource.username=your_user
spring.datasource.password=your_pass
spring.datasource.driverClassName=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

Then add the driver to pom.xml:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <version>42.6.0</version>
</dependency>
```

## Testing

Check `TESTING_GUIDE.md` for detailed examples of how to test the API with cURL.

Key things to verify:
- Admin can create users
- Viewers cannot create records (should get 403 error)
- Users can only see their own records
- Invalid amounts get rejected
- Duplicate usernames are rejected

## Database Schema

Three tables:

**roles**
- id
- name (unique)
- description

**users**
- id
- username (unique)
- email (unique)
- password (bcrypt encoded)
- role_id (foreign key)
- active (boolean)
- created_at, updated_at

**financial_records**
- id
- amount
- type (INCOME or EXPENSE)
- category
- date
- notes
- user_id (foreign key)
- deleted (for soft deletes)
- created_at, updated_at

## Design Decisions

**Why H2?** - Simple setup, works without a separate database server. Easy to replace later.

**Why soft deletes?** - Records are marked as deleted rather than removed. Preserves data and audit trails.

**Why BasicAuth?** - Simple and straightforward for this prototype. Could switch to JWT later.

**BigDecimal for amounts?** - Avoids floating point precision issues with money.

**DTOs?** - Keeps API stable even if internal models change. Also prevents accidentally exposing sensitive fields.

**Service layer security checks?** - More flexible than putting auth all in controllers. Business logic is cleaner.

## What's Not Included

- JWT tokens (uses Basic Auth)
- Pagination (all records returned)
- Rate limiting
- Swagger/OpenAPI docs
- Persistent file logging
- Full test suite

These could be added if needed. For now, keep it simple.

## Known Limitations

- Viewer can see dashboard once we fix that (currently blocked)
- No search functionality
- No bulk operations
- Analytics are basic (just sums and counts)
- No email notifications
- CORS allows all origins (` *` in config, should be tightened for production)

## Next Steps if Extending

1. Add JWT instead of Basic Auth
2. Add pagination to record listing
3. Add database persistence (PostgreSQL)
4. Add actual tests
5. Add API documentation with Swagger
6. Add proper logging to files
7. Add scheduled reports

## Questions?

Refer to the other docs:
- TESTING_GUIDE.md - How to test endpoints
- API_REFERENCE.md - All endpoints and request/response formats
- ARCHITECTURE.md - More details on how everything connects

---

Built with Java 17, Spring Boot 3.2.0
