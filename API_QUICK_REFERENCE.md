# API Quick Reference - Rikkei Bank Project

## 🔐 AUTHENTICATION

### Login
```
POST http://localhost:8080/api/v1/auth/login
Body: {
  "username": "admin",
  "password": "Admin@123"
}
Response: { accessToken, refreshToken }
```

### Register
```
POST http://localhost:8080/api/v1/auth/register
Body: {
  "username": "customer01",
  "password": "Password@123",
  "phoneNumber": "0987654321",
  "email": "customer01@gmail.com",
  "transactionPin": "1234",
  "fullName": "Nguyễn Văn A",
  "idNumber": "123456789"
}
Response: { accessToken, refreshToken }
```

### Logout
```
POST http://localhost:8080/api/v1/auth/logout
Authorization: Bearer <token>
```

### Refresh Token
```
POST http://localhost:8080/api/v1/auth/refresh
Body: { "refreshToken": "<refreshToken>" }
```

---

## 👤 USER MANAGEMENT

### Create User (STAFF/ADMIN only)
```
POST http://localhost:8080/api/v1/users
Authorization: Bearer <token>
Body: {
  "username": "newstaff01",
  "password": "Password@123",
  "phoneNumber": "0901234567",
  "email": "newstaff01@rikkeibank.local",
  "fullName": "Nhân Viên 01",
  "idNumber": "012345678",
  "transactionPin": "1234",
  "roleName": "STAFF"
}
```

### Get All Users
```
GET http://localhost:8080/api/v1/users?keyword=admin&page=0&size=20
Authorization: Bearer <token>
```

### Get User by ID
```
GET http://localhost:8080/api/v1/users/{id}
Authorization: Bearer <token>
```

### Update User
```
PUT http://localhost:8080/api/v1/users/{id}
Authorization: Bearer <token>
Body: {
  "phoneNumber": "0912345678",
  "email": "newemail@example.com"
}
```

### Delete User (ADMIN only)
```
DELETE http://localhost:8080/api/v1/users/{id}
Authorization: Bearer <token>
```

---

## 💳 ACCOUNT MANAGEMENT

### Get Balance
```
GET http://localhost:8080/api/v1/accounts/balance?userId={userId}&accountNumber={accountNumber}
Authorization: Bearer <token>
Response: {
  "accountNumber": "9704...",
  "accountType": "PAYMENT",
  "currency": "VND",
  "actualBalance": 5000000.00,
  "availableBalance": 5000000.00,
  "holdAmount": 0,
  "lastUpdated": "2026-06-10T07:33:04.904063",
  "status": "ACTIVE"
}
```

### Create Account (STAFF/ADMIN only)
```
POST http://localhost:8080/api/v1/accounts
Authorization: Bearer <token>
Body: {
  "currency": "VND"
}
Response: {
  "id": 10,
  "accountNumber": "9704...",
  "balance": 0.00,
  "currency": "VND",
  "active": true,
  "createdAt": "2026-06-10T10:15:30"
}
```

---

## 🔑 Bearer Token Usage

**All protected endpoints require**:
```
Headers: {
  "Authorization": "Bearer <accessToken>",
  "Content-Type": "application/json"
}
```

---

## 📋 Role Permissions

| Endpoint | ADMIN | STAFF | CUSTOMER |
|----------|-------|-------|----------|
| POST /api/v1/auth/login | ✓ | ✓ | ✓ |
| POST /api/v1/auth/register | ✓ | ✓ | ✓ |
| GET /api/v1/users | ✓ | ✓ | ✗ |
| POST /api/v1/users | ✓ | ✓ | ✗ |
| DELETE /api/v1/users/{id} | ✓ | ✗ | ✗ |
| GET /api/v1/accounts/balance | ✓ | ✓ | ✓ |
| POST /api/v1/accounts | ✓ | ✓ | ✗ |

---

## ✅ Common Response Format

**Success Response**:
```json
{
  "success": true,
  "message": "Mô tả thao tác",
  "data": { ... },
  "errors": null,
  "httpStatus": "200 OK"
}
```

**Error Response**:
```json
{
  "success": false,
  "message": "Mô tả lỗi",
  "data": null,
  "errors": ["Lỗi chi tiết"],
  "httpStatus": "400 Bad Request"
}
```

---

## 🔴 Common HTTP Status Codes

| Status | Meaning |
|--------|---------|
| 200 | OK - Success |
| 201 | Created - Resource created |
| 204 | No Content - Success (no body) |
| 400 | Bad Request - Invalid data |
| 401 | Unauthorized - Missing/invalid token |
| 403 | Forbidden - No permission |
| 404 | Not Found - Resource not found |
| 409 | Conflict - Duplicate (email/username) |
| 500 | Server Error |

---

## 📝 Environment Variables (For Postman)

```
{{baseUrl}} = http://localhost:8080
{{token}} = <accessToken_from_login>
{{refreshToken}} = <refreshToken_from_login>
{{apiVersion}} = /api/v1
```

---

## 💡 Tips & Notes

1. **Token Expiry**: Access token valid for 5 minutes, refresh token for 24 hours
2. **PIN**: Transaction PIN (4-12 chars) is for sensitive operations
3. **KYC**: Know Your Customer status - required for advanced features
4. **Unique Fields**: 
   - username (globally unique)
   - email (globally unique)
   - accountNumber (auto-generated, starts with "9704")
5. **Password**: Min 6 characters, encrypted with BCrypt
6. **Phone Number**: Optional format, stored as string
7. **Account Number**: Auto-generated 16-digit number (9704 + 12 random digits)

---

**Last Updated**: 2026-06-10

