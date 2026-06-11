# Hướng Dẫn API - Rikkei Bank Project

## Cấu Hình Cơ Bản
- **Base URL**: http://localhost:8080
- **Format Dữ Liệu**: JSON
- **Xác Thực**: Bearer Token (JWT)
- **Port**: 8080

---

## 1. AUTHENTICATION (Xác Thực)

### 1.1 Đăng Nhập (Login)

#### Thông Tin Request
- **Phương thức**: POST
- **URL**: http://localhost:8080/api/v1/auth/login
- **Authorization**: None (không cần token)
- **Content-Type**: application/json

**Body Request**:
```json
{
  "username": "admin",
  "password": "Admin@123"
}
```

**Thông tin chi tiết**:
- `username` (required): Tên đăng nhập của người dùng
- `password` (required): Mật khẩu (tối thiểu 6 ký tự)

---

#### Thông Tin Response
**Status**: 200 OK | **Response Time**: ~50 ms

```json
{
  "success": true,
  "message": "Đăng nhập thành công",
  "data": {
    "username": "admin",
    "email": "admin@rikkeibank.local",
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  },
  "errors": null,
  "httpStatus": "200 OK"
}
```

**Giải Thích Chi Tiết**:
- `success`: true (Đăng nhập thành công)
- `message`: "Đăng nhập thành công"
- `data.username`: Tên người dùng đăng nhập
- `data.email`: Email của người dùng
- `data.accessToken`: Mã JWT để sử dụng cho các request tiếp theo (hết hạn sau 5 phút)
- `data.refreshToken`: Mã để làm mới access token (hết hạn sau 24 giờ)
- `errors`: null (Không có lỗi)
- `httpStatus`: "200 OK"

**Lưu Ý**: Copy `accessToken` để dùng trong header `Authorization: Bearer <accessToken>` cho các request tiếp theo.

---

### 1.2 Đăng Ký (Register)

#### Thông Tin Request
- **Phương thức**: POST
- **URL**: http://localhost:8080/api/v1/auth/register
- **Authorization**: None
- **Content-Type**: application/json

**Body Request**:
```json
{
  "username": "customer01",
  "password": "Password@123",
  "phoneNumber": "0987654321",
  "email": "customer01@gmail.com",
  "transactionPin": "1234",
  "fullName": "Nguyễn Văn A",
  "idNumber": "123456789"
}
```

**Thông tin chi tiết**:
- `username` (required): Tên đăng nhập (phải duy nhất)
- `password` (required): Mật khẩu (tối thiểu 6 ký tự)
- `phoneNumber` (required): Số điện thoại
- `email` (required): Email (phải hợp lệ và duy nhất)
- `transactionPin` (required): PIN giao dịch (4-12 ký tự)
- `fullName` (required): Tên đầy đủ
- `idNumber` (required): Số CMND/CCCD

---

#### Thông Tin Response
**Status**: 201 CREATED | **Response Time**: ~100 ms

```json
{
  "success": true,
  "message": "Đăng ký tài khoản thành công",
  "data": {
    "username": "customer01",
    "email": "customer01@gmail.com",
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  },
  "errors": null,
  "httpStatus": "201 CREATED"
}
```

**Giải Thích Chi Tiết**:
- `success`: true (Đăng ký thành công)
- `message`: "Đăng ký tài khoản thành công"
- `data`: Chứa token đăng nhập
- `accessToken`: JWT token để đăng nhập ngay sau khi đăng ký
- `refreshToken`: Token để làm mới access token

**Lưu Ý**: 
- Khi đăng ký, tài khoản customer sẽ được tạo kèm:
  - 1 Account (Tài khoản thanh toán) với số dư ban đầu = 0
  - 1 KYC Profile (hồ sơ KYC) với trạng thái PENDING
- Bạn có thể đăng nhập ngay après đăng ký bằng username và password vừa tạo

---

### 1.3 Refresh Token

#### Thông Tin Request
- **Phương thức**: POST
- **URL**: http://localhost:8080/api/v1/auth/refresh
- **Authorization**: Bearer Token
- **Content-Type**: application/json

**Body Request**:
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

---

#### Thông Tin Response
**Status**: 200 OK

```json
{
  "success": true,
  "message": "Refresh token thành công",
  "data": {
    "username": "admin",
    "email": "admin@rikkeibank.local",
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  },
  "errors": null,
  "httpStatus": "200 OK"
}
```

---

### 1.4 Đăng Xuất (Logout)

#### Thông Tin Request
- **Phương thức**: POST
- **URL**: http://localhost:8080/api/v1/auth/logout
- **Authorization**: Bearer Token (bắt buộc)
- **Headers**: Authorization: Bearer <accessToken>

---

#### Thông Tin Response
**Status**: 200 OK

```json
{
  "success": true,
  "message": "Đăng xuất thành công",
  "data": null,
  "errors": null,
  "httpStatus": "200 OK"
}
```

---

## 2. ACCOUNT (Tài Khoản)

### 2.1 Lấy Số Dư Tài Khoản (Get Balance)

#### Thông Tin Request
- **Phương thức**: GET
- **URL**: http://localhost:8080/api/v1/accounts/balance?userId=1&accountNumber=97041234567890
- **Authorization**: Bearer Token (bắt buộc)
- **Query Parameters**:
  - `userId` (required): ID người dùng
  - `accountNumber` (required): Số tài khoản

---

#### Thông Tin Response
**Status**: 200 OK | **Response Time**: ~45 ms

```json
{
  "success": true,
  "message": "Van tin so du tai khoan thanh cong",
  "data": {
    "accountNumber": "97041234567890",
    "accountType": "PAYMENT",
    "currency": "VND",
    "actualBalance": 5000000.00,
    "availableBalance": 5000000.00,
    "holdAmount": 0,
    "lastUpdated": "2026-06-10T07:33:04.904063",
    "status": "ACTIVE"
  },
  "errors": null,
  "httpStatus": "200 OK"
}
```

**Giải Thích Chi Tiết**:
- `success`: true (Lấy số dư thành công)
- `message`: "Van tin so du tai khoan thanh cong"
- `data.accountNumber`: Số tài khoản
- `data.accountType`: Loại tài khoản (PAYMENT = thanh toán)
- `data.currency`: Đơn vị tiền tệ (VND)
- `data.actualBalance`: Số dư thực tế (5.000.000 VND)
- `data.availableBalance`: Số dư khả dụng (số tiền có thể sử dụng)
- `data.holdAmount`: Số tiền bị phong tỏa/tạm giữ
- `data.lastUpdated`: Thời gian cập nhật cuối cùng
- `data.status`: Trạng thái tài khoản (ACTIVE = đang hoạt động)

---

### 2.2 Tạo Tài Khoản (Create Account)

#### Thông Tin Request
- **Phương thức**: POST
- **URL**: http://localhost:8080/api/v1/accounts
- **Authorization**: Bearer Token (bắt buộc, role STAFF hoặc ADMIN)
- **Content-Type**: application/json

**Body Request**:
```json
{
  "currency": "VND"
}
```

**Thông tin chi tiết**:
- `currency` (required): Đơn vị tiền tệ (VND, USD, ...)

---

#### Thông Tin Response
**Status**: 201 CREATED | **Response Time**: ~60 ms

```json
{
  "success": true,
  "message": "Tạo tài khoản thành công",
  "data": {
    "id": 10,
    "accountNumber": "9704" + <số ngẫu nhiên 13 chữ số>,
    "balance": 0.00,
    "currency": "VND",
    "active": true,
    "createdAt": "2026-06-10T10:15:30.123456"
  },
  "errors": null,
  "httpStatus": "201 CREATED"
}
```

**Giải Thích Chi Tiết**:
- `success`: true (Tạo tài khoản thành công)
- `message`: "Tạo tài khoản thành công"
- `data.id`: ID của tài khoản vừa tạo
- `data.accountNumber`: Số tài khoản được tạo tự động (bắt đầu với "9704")
- `data.balance`: Số dư ban đầu = 0
- `data.currency`: Đơn vị tiền tệ
- `data.active`: Trạng thái hoạt động (true = đang hoạt động)
- `data.createdAt`: Thời gian tạo tài khoản

---

## 3. USER (Người Dùng)

### 3.1 Tạo Người Dùng (Create User)

#### Thông Tin Request
- **Phương thức**: POST
- **URL**: http://localhost:8080/api/v1/users
- **Authorization**: Bearer Token (bắt buộc, role STAFF hoặc ADMIN)
- **Content-Type**: application/json

**Body Request**:
```json
{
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

**Thông tin chi tiết**:
- `username` (required): Tên đăng nhập (phải duy nhất)
- `password` (required): Mật khẩu (tối thiểu 6 ký tự)
- `phoneNumber` (required): Số điện thoại
- `email` (required): Email (phải hợp lệ)
- `fullName` (required): Tên đầy đủ
- `idNumber` (required): Số CMND/CCCD
- `transactionPin` (required): PIN giao dịch (4-12 ký tự)
- `roleName` (required): Vai trò (STAFF, ADMIN, CUSTOMER)

---

#### Thông Tin Response
**Status**: 201 CREATED | **Response Time**: ~80 ms

```json
{
  "success": true,
  "message": "Tạo người dùng thành công",
  "data": {
    "id": 15,
    "username": "newstaff01",
    "phoneNumber": "0901234567",
    "email": "newstaff01@rikkeibank.local",
    "isActive": true,
    "isKyc": false,
    "roleName": "STAFF",
    "createdAt": "2026-06-10T09:45:54.625627"
  },
  "errors": null,
  "httpStatus": "201 CREATED"
}
```

**Giải Thích Chi Tiết**:
- `success`: true (Tạo người dùng thành công)
- `message`: "Tạo người dùng thành công"
- `data.id`: ID của người dùng vừa tạo
- `data.username`: Tên đăng nhập
- `data.phoneNumber`: Số điện thoại
- `data.email`: Email
- `data.isActive`: Trạng thái hoạt động (true = đang hoạt động)
- `data.isKyc`: Trạng thái KYC (false = chưa xác thực)
- `data.roleName`: Vai trò của người dùng
- `data.createdAt`: Thời gian tạo

**Lưu Ý**: 
- Nếu `roleName` = "CUSTOMER", hệ thống sẽ tự động tạo Account và KYC Profile
- Nếu `roleName` = "STAFF" hoặc "ADMIN", chỉ tạo người dùng mà không tạo Account

---

### 3.2 Lấy Danh Sách Người Dùng (Get Users)

#### Thông Tin Request
- **Phương thức**: GET
- **URL**: http://localhost:8080/api/v1/users?keyword=admin&page=0&size=20
- **Authorization**: Bearer Token (bắt buộc, role STAFF hoặc ADMIN)
- **Query Parameters**:
  - `keyword` (optional): Từ khóa tìm kiếm (username, email, hoặc phone number)
  - `page` (optional, default=0): Số trang
  - `size` (optional, default=20): Số bản ghi mỗi trang

---

#### Thông Tin Response
**Status**: 200 OK | **Response Time**: ~50 ms

```json
{
  "success": true,
  "message": "Lấy danh sách người dùng thành công",
  "data": {
    "content": [
      {
        "id": 1,
        "username": "admin",
        "phoneNumber": "0900000001",
        "email": "admin@rikkeibank.local",
        "isActive": true,
        "isKyc": true,
        "roleName": "ADMIN",
        "createdAt": "2026-06-09T21:30:06.367591"
      },
      {
        "id": 2,
        "username": "staff",
        "phoneNumber": "0900000002",
        "email": "staff@rikkeibank.local",
        "isActive": true,
        "isKyc": true,
        "roleName": "STAFF",
        "createdAt": "2026-06-09T21:30:06.444878"
      }
    ],
    "totalElements": 2,
    "totalPages": 1,
    "size": 20,
    "number": 0,
    "empty": false,
    "first": true,
    "last": true
  },
  "errors": null,
  "httpStatus": "200 OK"
}
```

**Giải Thích Chi Tiết**:
- `success`: true (Lấy danh sách thành công)
- `message`: "Lấy danh sách người dùng thành công"
- `data.content`: Mảng chứa danh sách người dùng
- `data.totalElements`: Tổng số bản ghi
- `data.totalPages`: Tổng số trang
- `data.size`: Số bản ghi mỗi trang
- `data.number`: Số trang hiện tại (0-indexed)
- `data.empty`: Danh sách có rỗng hay không
- `data.first`: Có phải trang đầu tiên không
- `data.last`: Có phải trang cuối cùng không

---

### 3.3 Lấy Thông Tin Người Dùng (Get User by ID)

#### Thông Tin Request
- **Phương thức**: GET
- **URL**: http://localhost:8080/api/v1/users/1
- **Authorization**: Bearer Token (bắt buộc)

---

#### Thông Tin Response
**Status**: 200 OK

```json
{
  "success": true,
  "message": "Lấy thông tin người dùng thành công",
  "data": {
    "id": 1,
    "username": "admin",
    "phoneNumber": "0900000001",
    "email": "admin@rikkeibank.local",
    "isActive": true,
    "isKyc": true,
    "roleName": "ADMIN",
    "createdAt": "2026-06-09T21:30:06.367591"
  },
  "errors": null,
  "httpStatus": "200 OK"
}
```

---

### 3.4 Cập Nhật Người Dùng (Update User)

#### Thông Tin Request
- **Phương thức**: PUT
- **URL**: http://localhost:8080/api/v1/users/1
- **Authorization**: Bearer Token (bắt buộc)
- **Content-Type**: application/json

**Body Request**:
```json
{
  "phoneNumber": "0912345678",
  "email": "newemail@example.com"
}
```

---

#### Thông Tin Response
**Status**: 200 OK

```json
{
  "success": true,
  "message": "Cập nhật người dùng thành công",
  "data": {
    "id": 1,
    "username": "admin",
    "phoneNumber": "0912345678",
    "email": "newemail@example.com",
    "isActive": true,
    "isKyc": true,
    "roleName": "ADMIN",
    "createdAt": "2026-06-09T21:30:06.367591"
  },
  "errors": null,
  "httpStatus": "200 OK"
}
```

---

### 3.5 Xóa Người Dùng (Delete User)

#### Thông Tin Request
- **Phương thức**: DELETE
- **URL**: http://localhost:8080/api/v1/users/5
- **Authorization**: Bearer Token (bắt buộc, role ADMIN)

---

#### Thông Tin Response
**Status**: 204 NO CONTENT

```json
{
  "success": true,
  "message": "Xóa người dùng thành công",
  "data": null,
  "errors": null,
  "httpStatus": "204 NO_CONTENT"
}
```

---

## HTTP Status Codes

| Status Code | Ý Nghĩa |
|-------------|---------|
| 200 OK | Yêu cầu thành công |
| 201 CREATED | Tạo mới thành công |
| 204 NO CONTENT | Xóa/Cập nhật thành công (không có body response) |
| 400 Bad Request | Dữ liệu yêu cầu không hợp lệ |
| 401 Unauthorized | Không xác thực (thiếu token) |
| 403 Forbidden | Không có quyền truy cập |
| 404 Not Found | Không tìm thấy tài nguyên |
| 409 Conflict | Dữ liệu đã tồn tại (ví dụ email/username trùng) |
| 500 Internal Server Error | Lỗi server |

---

## Xác Thực (Authentication)

Tất cả các endpoint (ngoại trừ `/api/v1/auth/login`, `/api/v1/auth/register`) yêu cầu **Bearer Token** trong header:

```
Authorization: Bearer <accessToken>
```

**Ví dụ**:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTYxNjIzOTAyMn0.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c
```

---

## Từ Lực - Vai Trò (Roles)

| Vai Trò | Quyền Hạn |
|---------|---------|
| ADMIN | Quản lý toàn bộ hệ thống, tạo/sửa/xóa người dùng, xem báo cáo |
| STAFF | Quản lý khách hàng, xử lý giao dịch, xem số dư tài khoản |
| CUSTOMER | Xem số dư, thực hiện chuyển tiền, xem lịch sử giao dịch |

---

## Lưu Ý Quan Trọng

1. **Token Hết Hạn**: Access token hết hạn sau 5 phút. Dùng refresh token để lấy token mới.
2. **Mật Khẩu**: Được mã hóa bằng BCrypt, không thể lấy lại (chỉ reset).
3. **Email/Username**: Phải duy nhất trong hệ thống.
4. **Transaction Pin**: Được sử dụng để xác thực các giao dịch nhạy cảm (chuyển tiền, ...).
5. **KYC**: Trạng thái KYC (Know Your Customer) - cần xác thực thông tin cá nhân để các chức năng như chuyển tiền hoạt động.

---

**Phiên bản**: 1.0  
**Cập nhật lần cuối**: 2026-06-10  
**Tác giả**: Rikkei Bank Development Team

