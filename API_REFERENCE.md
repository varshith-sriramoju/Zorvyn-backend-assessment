# API Reference

Quick reference for all endpoints. Base URL: `http://localhost:8080`

All endpoints except `/api/auth/login` and `/api/auth/health` require Basic Authentication.

## Auth Endpoints

### Login
```
POST /api/auth/login
```

Request:
```json
{
  "username": "admin",
  "password": "admin123"
}
```

Response (200):
```json
{
  "username": "admin",
  "email": "admin@finance.com",
  "role": "ADMIN",
  "message": "Login successful"
}
```

Response (401):
```json
{
  "message": "Invalid credentials"
}
```

### Health Check
```
GET /api/auth/health
```

Response: `Finance Backend API is running`

---

## User Endpoints

### Create User
```
POST /api/users
Auth: Required (ADMIN only)
```

Request:
```json
{
  "username": "john",
  "email": "john@example.com",
  "password": "securepass",
  "roleName": "ANALYST"
}
```

Response (201):
```json
{
  "id": 4,
  "username": "john",
  "email": "john@example.com",
  "roleName": "ANALYST",
  "active": true,
  "createdAt": "2026-04-01T18:00:00",
  "updatedAt": "2026-04-01T18:00:00"
}
```

### List All Users
```
GET /api/users
Auth: Required (ADMIN only)
```

Response (200): Array of user objects

### Get User by ID
```
GET /api/users/{id}
Auth: Required
```

Response (200): User object

Response (404): User not found

### Get User by Username
```
GET /api/users/username/{username}
Auth: Required
```

Response (200): User object

### Update User
```
PUT /api/users/{id}
Auth: Required
```

Request (all fields optional):
```json
{
  "email": "newemail@example.com",
  "active": true,
  "roleName": "ANALYST"
}
```

Note: Non-admins can only edit their own account and cannot change role/status.

Response (200): Updated user object

### Delete User
```
DELETE /api/users/{id}
Auth: Required (ADMIN only)
```

Response (204): No content

### Update User Status
```
PUT /api/users/{id}/status?active=true
Auth: Required (ADMIN only)
```

Response (204): No content

---

## Record Endpoints

### Create Record
```
POST /api/records
Auth: Required (ANALYST+ only, not VIEWER)
```

Request:
```json
{
  "amount": 1500.00,
  "type": "INCOME",
  "category": "Freelance",
  "date": "2026-04-01",
  "notes": "Optional notes"
}
```

Valid types: `INCOME` or `EXPENSE`

Response (201):
```json
{
  "id": 1,
  "amount": 1500.00,
  "type": "INCOME",
  "category": "Freelance",
  "date": "2026-04-01",
  "notes": "Optional notes",
  "username": "analyst",
  "createdAt": "2026-04-01T18:00:00",
  "updatedAt": "2026-04-01T18:00:00"
}
```

Response (403): If user is VIEWER

### List User Records
```
GET /api/records
Auth: Required
```

Response (200): Array of record objects (newest first)

### Get Record by ID
```
GET /api/records/{id}
Auth: Required
```

Response (200): Record object

Response (404): Record not found

### Filter by Category
```
GET /api/records/category/{categoryName}
Auth: Required
```

Response (200): Array of records in that category

### Filter by Type
```
GET /api/records/type/{INCOME or EXPENSE}
Auth: Required
```

Response (200): Array of records of that type

Response (400): If type is invalid

### Filter by Date Range
```
GET /api/records/date-range?startDate=2026-04-01&endDate=2026-04-30
Auth: Required
```

Date format: `YYYY-MM-DD`

Response (200): Array of records in date range

Response (400): If start date is after end date

### Update Record
```
PUT /api/records/{id}
Auth: Required (ANALYST+)
```

Request (all optional):
```json
{
  "amount": 1600.00,
  "category": "Updated Category",
  "date": "2026-04-02",
  "notes": "Updated notes"
}
```

Response (200): Updated record object

### Delete Record
```
DELETE /api/records/{id}
Auth: Required (ANALYST+)
```

Response (204): No content

(Record is soft-deleted, not actually removed)

---

## Dashboard Endpoints

### Get Summary
```
GET /api/dashboard/summary
Auth: Required (ANALYST+ only, not VIEWER)
```

Response (200):
```json
{
  "totalIncome": 5000.00,
  "totalExpense": 350.00,
  "netBalance": 4650.00,
  "totalTransactions": 5,
  "activeRecordsCount": 5
}
```

### Get Category Totals
```
GET /api/dashboard/category-totals
Auth: Required (ANALYST+)
```

Response (200):
```json
{
  "Salary": 5000.00,
  "Freelance": 500.00,
  "Groceries": 200.00,
  "Utils": 150.00
}
```

### Get Monthly Summary
```
GET /api/dashboard/monthly/{month}
Auth: Required (ANALYST+)
```

Month format: `YYYY-MM`

Response (200):
```json
{
  "month": "2026-04",
  "income": 5000.00,
  "expense": 350.00,
  "netBalance": 4650.00
}
```

---

## HTTP Status Codes

| Code | Meaning |
|------|---------|
| 200 | OK - Request succeeded |
| 201 | Created - New resource created |
| 204 | No Content - Request succeeded, no response body |
| 400 | Bad Request - Invalid input or validation error |
| 401 | Unauthorized - Authentication failed |
| 403 | Forbidden - Access denied (insufficient permissions) |
| 404 | Not Found - Resource doesn't exist |
| 409 | Conflict - Resource already exists (duplicate) |
| 500 | Server Error - Something went wrong |

---

## Error Response Format

All errors follow this format:

```json
{
  "status": 400,
  "message": "Descriptive error message",
  "error": "Error Type",
  "timestamp": 1704057600000,
  "path": "/api/endpoint"
}
```

---

## Permission Matrix

| Action | VIEWER | ANALYST | ADMIN |
|--------|--------|---------|-------|
| View own records | ✓ | ✓ | ✓ |
| Create records | ✗ | ✓ | ✓ |
| Update records | ✗ | ✓ | ✓ |
| Delete records | ✗ | ✓ | ✓ |
| View dashboard | ✗ | ✓ | ✓ |
| Create users | ✗ | ✗ | ✓ |
| View all users | ✗ | ✗ | ✓ |
| Update any user | ✗ | ✗ | ✓ |
| Delete users | ✗ | ✗ | ✓ |

---

## Authentication

All protected endpoints use Basic Authentication.

Header format:
```
Authorization: Basic base64(username:password)
```

Example with admin/admin123:
```
Authorization: Basic YWRtaW46YWRtaW4xMjM=
```

Use `echo -n "username:password" | base64` to encode credentials.

---

## Common Issues

**401 Unauthorized** - Bad credentials or user is inactive

**403 Forbidden** - User role doesn't have permission for this operation

**404 Not Found** - Resource ID doesn't exist

**400 Bad Request** - Check error message:
- Email format invalid
- Amount must be positive
- Username already taken
- Invalid record type (must be INCOME or EXPENSE)
- Missing required field

---

Done! See TESTING_GUIDE.md for actual cURL examples.
