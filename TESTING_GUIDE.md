# Testing the Finance API

Quick guide to test the API manually using cURL. All examples assume the app is running on `http://localhost:8080`.

## Starting the App

```bash
mvn spring-boot:run
```

Wait for it to say "Started FinanceBackendApplication". Then you're ready to test.

## Basic Login Test

Get a token by logging in with one of the default users:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

Should return something like:
```json
{
  "username": "admin",
  "email": "admin@finance.com",
  "role": "ADMIN",
  "message": "Login successful"
}
```

## Health Check

```bash
curl http://localhost:8080/api/auth/health
```

Response: `Finance Backend API is running`

## Testing Users

### Create a New User (admin only)

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YWRtaW46YWRtaW4xMjM=" \
  -d '{
    "username": "john",
    "email": "john@example.com",
    "password": "secret123",
    "roleName": "ANALYST"
  }'
```

Note: Base64(`admin:admin123`) = `YWRtaW46YWRtaW4xMjM=`

Should return 201 Created with user details.

### Try to Create User as Non-Admin (Test Permissions)

Using analyst credentials (Base64 = `YW5hbHlzdDphbmFseXN0MTIz`):

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz" \
  -d '{
    "username": "hackeruser",
    "email": "hacker@example.com",
    "password": "password",
    "roleName": "ADMIN"
  }'
```

Should return 403 Forbidden - good, permission check works.

### Get All Users

```bash
curl http://localhost:8080/api/users \
  -H "Authorization: Basic YWRtaW46YWRtaW4xMjM="
```

Lists all users. Only works as admin.

### Get Specific User

```bash
curl http://localhost:8080/api/users/1 \
  -H "Authorization: Basic YWRtaW46YWRtaW4xMjM="
```

## Testing Financial Records

### Create an Income Record

As analyst:

```bash
curl -X POST http://localhost:8080/api/records \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz" \
  -d '{
    "amount": 5000,
    "type": "INCOME",
    "category": "Salary",
    "date": "2026-04-01",
    "notes": "Monthly salary"
  }'
```

Should return 201 with the record details including an ID.

### Create an Expense Record

```bash
curl -X POST http://localhost:8080/api/records \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz" \
  -d '{
    "amount": 150.50,
    "type": "EXPENSE",
    "category": "Groceries",
    "date": "2026-04-01"
  }'
```

### Try to Create as Viewer (Test Permissions)

Viewer credentials: Base64(`viewer:viewer123`) = `dmlld2VyOnZpZXdlcjEyMw==`

```bash
curl -X POST http://localhost:8080/api/records \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic dmlld2VyOnZpZXdlcjEyMw==" \
  -d '{
    "amount": 100,
    "type": "INCOME",
    "category": "Test",
    "date": "2026-04-01"
  }'
```

Should return 403 - Viewers cannot create records.

### Get All Records

```bash
curl http://localhost:8080/api/records \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz"
```

Lists all your records in reverse date order.

### Get Specific Record

```bash
curl http://localhost:8080/api/records/1 \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz"
```

### Filter by Category

```bash
curl http://localhost:8080/api/records/category/Salary \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz"
```

### Filter by Type

```bash
curl http://localhost:8080/api/records/type/INCOME \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz"
```

### Filter by Date Range

```bash
curl "http://localhost:8080/api/records/date-range?startDate=2026-04-01&endDate=2026-04-30" \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz"
```

### Update a Record

```bash
curl -X PUT http://localhost:8080/api/records/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz" \
  -d '{
    "amount": 5500,
    "notes": "Updated notes"
  }'
```

### Delete a Record

```bash
curl -X DELETE http://localhost:8080/api/records/1 \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz"
```

Returns 204 (deleted). Record is marked as deleted but not removed from DB.

## Testing Dashboard

### Get Summary

```bash
curl http://localhost:8080/api/dashboard/summary \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz"
```

Returns:
```json
{
  "totalIncome": 5000.00,
  "totalExpense": 150.50,
  "netBalance": 4849.50,
  "totalTransactions": 2,
  "activeRecordsCount": 2
}
```

### Test Viewer Cannot Access Dashboard

```bash
curl http://localhost:8080/api/dashboard/summary \
  -H "Authorization: Basic dmlld2VyOnZpZXdlcjEyMw=="
```

Should return 403 - Viewers cannot access dashboard.

## Validation Tests

### Invalid Email

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YWRtaW46YWRtaW4xMjM=" \
  -d '{
    "username": "test",
    "email": "not-an-email",
    "password": "pass",
    "roleName": "ANALYST"
  }'
```

Returns 400 with error message about invalid email format.

### Duplicate Username

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YWRtaW46YWRtaW4xMjM=" \
  -d '{
    "username": "admin",
    "email": "newemail@test.com",
    "password": "pass",
    "roleName": "ANALYST"
  }'
```

Returns 409 Conflict - username already taken.

### Negative Amount

```bash
curl -X POST http://localhost:8080/api/records \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz" \
  -d '{
    "amount": -100,
    "type": "INCOME",
    "category": "Test",
    "date": "2026-04-01"
  }'
```

Returns 400 - Amount must be positive.

### Missing Required Fields

```bash
curl -X POST http://localhost:8080/api/records \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz" \
  -d '{
    "type": "INCOME"
  }'
```

Returns 400 with validation errors for missing fields.

### Invalid Record Type

```bash
curl -X POST http://localhost:8080/api/records \
  -H "Content-Type: application/json" \
  -H "Authorization: Basic YW5hbHlzdDphbmFseXN0MTIz" \
  -d '{
    "amount": 100,
    "type": "SAVINGS",
    "category": "Test",
    "date": "2026-04-01"
  }'
```

Returns 400 - type must be INCOME or EXPENSE.

## Base64 Encoding Table

Need to create your own auth header? Use Base64:

```bash
# For admin:admin123
echo -n "admin:admin123" | base64
# → YWRtaW46YWRtaW4xMjM=

# For analyst:analyst123
echo -n "analyst:analyst123" | base64
# → YW5hbHlzdDphbmFseXN0MTIz

# For viewer:viewer123
echo -n "viewer:viewer123" | base64
# → dmlld2VyOnZpZXdlcjEyMw==

# For custom user:password
echo -n "username:password" | base64
```

## H2 Console

Want to see the database directly?

Go to: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:financedb`
- Username: `sa`
- Password: (leave blank)

Click Connect. You can run SQL queries to inspect the data:

```sql
SELECT * FROM USERS;
SELECT * FROM FINANCIAL_RECORDS;
SELECT * FROM ROLES;
```

## Common Issues

**401 Unauthorized**: Check your credentials are correct. Username/password wrong or user is inactive.

**403 Forbidden**: Permission denied. Role doesn't have access to this operation. Check if user is admin/analyst/viewer.

**404 Not Found**: Resource doesn't exist. Wrong ID or record was deleted.

**400 Bad Request**: Validation error. Check error message for what's wrong (email format, missing field, etc).

**500 Server Error**: Something broke. Check console for stack trace.

## Quick Test Checklist

- [ ] Health check returns OK
- [ ] Can login as admin
- [ ] Admin can create new user
- [ ] Analyst cannot create users
- [ ] Analyst can create records
- [ ] Viewer cannot create records
- [ ] Can view own records
- [ ] Can filter records by category
- [ ] Can filter records by date range
- [ ] Dashboard totals are correct
- [ ] Viewer cannot see dashboard
- [ ] Invalid inputs return 400
- [ ] Duplicate username returns 409

---

Done! Check API_REFERENCE.md for more details on each endpoint.
