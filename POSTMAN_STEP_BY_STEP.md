# Postman Testing Guide - Finance Backend API

## 🧩 Step 1: Start Your App
```bash
mvn spring-boot:run
```
✅ App runs on: http://localhost:8080

---

## 🧩 Step 2: Create Collection in Postman

1. Click **New** → **Collection**
2. Name: `Finance Backend API`
3. Click **Create**

---

## 🧩 Step 3: Create Your First Request - CREATE USER

### Request Setup:
```
Method:  POST
URL:     http://localhost:8080/api/users
```

### Headers (Click "Headers" tab):
| Key | Value |
|-----|-------|
| Content-Type | application/json |
| Authorization | Basic YWRtaW46YWRtaW4xMjM= |

**Note:** `YWRtaW46YWRtaW4xMjM=` is Base64 of `admin:admin123`

### Body (Click "Body" → Select "raw" → Select "JSON"):

```json
{
  "username": "varshi",
  "email": "varshi@gmail.com",
  "password": "Varshi@123",
  "roleName": "ANALYST"
}
```

### Click **Send** ✅

Expected Response (201 Created):
```json
{
  "id": 4,
  "username": "varshi",
  "email": "varshi@gmail.com",
  "roleName": "ANALYST",
  "active": true,
  "createdAt": "2026-04-01T18:00:00",
  "updatedAt": "2026-04-01T18:00:00"
}
```

---

## 🧩 Step 4: Test Different Roles

### Create VIEWER User:
```json
{
  "username": "viewer_user",
  "email": "viewer@gmail.com",
  "password": "ViewerPass@123",
  "roleName": "VIEWER"
}
```

### Create ADMIN User:
```json
{
  "username": "admin_user",
  "email": "admin@gmail.com",
  "password": "AdminPass@123",
  "roleName": "ADMIN"
}
```

---

## 🧩 Step 5: Test Login

### Create New Request:
```
Method:  POST
URL:     http://localhost:8080/api/auth/login
```

### Body:
```json
{
  "username": "admin",
  "password": "admin123"
}
```

### Click **Send** ✅

Response:
```json
{
  "username": "admin",
  "email": "admin@finance.com",
  "role": "ADMIN",
  "message": "Login successful"
}
```

---

## 🧩 Step 6: Create Financial Record

### Request Setup:
```
Method:  POST
URL:     http://localhost:8080/api/records
```

### Headers:
| Key | Value |
|-----|-------|
| Content-Type | application/json |
| Authorization | Basic YW5hbHlzdDphbmFseXN0MTIz |

**Note:** `YW5hbHlzdDphbmFseXN0MTIz` is Base64 of `analyst:analyst123`

### Body:
```json
{
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2026-04-01",
  "notes": "Monthly salary"
}
```

### Click **Send** ✅

Response (201 Created):
```json
{
  "id": 1,
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2026-04-01",
  "notes": "Monthly salary",
  "username": "analyst",
  "createdAt": "2026-04-01T18:00:00",
  "updatedAt": "2026-04-01T18:00:00"
}
```

---

## 🧩 Step 7: Get Dashboard Summary

### Request Setup:
```
Method:  GET
URL:     http://localhost:8080/api/dashboard/summary
```

### Headers:
| Key | Value |
|-----|-------|
| Authorization | Basic YW5hbHlzdDphbmFseXN0MTIz |

### Body: (leave empty)

### Click **Send** ✅

Response:
```json
{
  "totalIncome": 5000.00,
  "totalExpense": 0.00,
  "netBalance": 5000.00,
  "totalTransactions": 1,
  "activeRecordsCount": 1
}
```

---

## 🧩 Step 8: Test Permission Denied (VIEWER)

### Create New Request:
```
Method:  POST
URL:     http://localhost:8080/api/records
```

### Headers:
| Key | Value |
|-----|-------|
| Content-Type | application/json |
| Authorization | Basic dmlld2VyOnZpZXdlcjEyMw== |

**Note:** `dmlld2VyOnZpZXdlcjEyMw==` is Base64 of `viewer:viewer123`

### Body:
```json
{
  "amount": 100,
  "type": "EXPENSE",
  "category": "Test",
  "date": "2026-04-01"
}
```

### Click **Send** ✅

Expected Response (403 Forbidden):
```json
{
  "status": 403,
  "message": "Viewers cannot create records",
  "error": "Access Denied",
  "timestamp": 1704057600000,
  "path": "/api/records"
}
```

---

## 🧩 Step 9: Test Validation Error (Invalid Email)

### Create New Request:
```
Method:  POST
URL:     http://localhost:8080/api/users
```

### Headers:
| Key | Value |
|-----|-------|
| Content-Type | application/json |
| Authorization | Basic YWRtaW46YWRtaW4xMjM= |

### Body:
```json
{
  "username": "testuser",
  "email": "not-an-email",
  "password": "Pass@123",
  "roleName": "ANALYST"
}
```

### Click **Send** ✅

Expected Response (400 Bad Request):
```json
{
  "status": 400,
  "message": "Email should be valid",
  "error": "Validation Failed",
  "timestamp": 1704057600000,
  "path": "/api/users"
}
```

---

## 🧩 Default Users (Pre-created)

Use these to test:

| Username | Password | Role | Base64 |
|----------|----------|------|--------|
| admin | admin123 | ADMIN | YWRtaW46YWRtaW4xMjM= |
| analyst | analyst123 | ANALYST | YW5hbHlzdDphbmFseXN0MTIz |
| viewer | viewer123 | VIEWER | dmlld2VyOnZpZXdlcjEyMw== |

---

## 🧩 Base64 Encoding (if you need custom credentials)

Use this to generate Base64:
```bash
echo -n "username:password" | base64
```

Or use online: https://www.base64encode.org/

Example:
```
Input: admin:admin123
Output: YWRtaW46YWRtaW4xMjM=
```

---

## 🧩 All API Endpoints

### Auth
- `POST /api/auth/login` - Login
- `GET /api/auth/health` - Health check

### Users (ADMIN only to create)
- `POST /api/users` - Create user
- `GET /api/users` - List all users
- `GET /api/users/{id}` - Get user by ID
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Records (ANALYST+ only)
- `POST /api/records` - Create record
- `GET /api/records` - List records
- `GET /api/records/{id}` - Get record
- `GET /api/records/category/{name}` - Filter by category
- `GET /api/records/type/{INCOME|EXPENSE}` - Filter by type
- `GET /api/records/date-range?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD` - Filter by date
- `PUT /api/records/{id}` - Update record
- `DELETE /api/records/{id}` - Delete record

### Dashboard (ANALYST+ only)
- `GET /api/dashboard/summary` - Get totals
- `GET /api/dashboard/category-totals` - Category breakdown
- `GET /api/dashboard/monthly/{YYYY-MM}` - Monthly summary

---

## 🧩 Quick Test Checklist

- [ ] Login works with admin/admin123
- [ ] Can create user with ANALYST role
- [ ] Cannot create user as non-admin (403 error)
- [ ] Can create record with analyst account
- [ ] Viewer cannot create record (403 error)
- [ ] Dashboard works for analyst
- [ ] Invalid email returns 400 error
- [ ] Duplicate username returns 409 error

---

## 🧩 Troubleshooting

| Issue | Solution |
|-------|----------|
| Connection refused | Make sure app is running: `mvn spring-boot:run` |
| 401 Unauthorized | Check Authorization header and credentials |
| 403 Forbidden | Check user role - might not have permission |
| 400 Bad Request | Check JSON format and required fields |
| 404 Not Found | Check URL endpoint and ID |

---

That's it! Start with **Step 3** and follow along. Happy testing! 🚀
