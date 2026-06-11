# Báo Cáo Trạng Thái Dự Án Rikkei Bank

## 📋 Tóm Tắt Trạng Thái

| Chức Năng | Chi Tiết | Điểm | Trạng Thái | Ghi Chú |
|:---|:---|:--:|:---:|:---|
| **FR-01** | Đăng nhập hệ thống (Cấp phát JWT) | 5 | ✅ **DONE** | Implemented với Spring Security + JWT |
| **FR-02** | Xoay vòng Token (Refresh Token) | 5 | ✅ **DONE** | Sử dụng RefreshToken entity, TTL tùy chỉnh |
| **FR-03** | Đăng xuất (Revoke Token) | 5 | ✅ **DONE** | Token thêm vào TokenBlackList (DB) |
| **FR-04** | Đăng ký mở tài khoản + KYC upload | 10 | ✅ **DONE** | Register + auto-create Account, KYC upload file |
| **FR-05** | CRUD User & Tài khoản + Phân trang | 5 | ✅ **DONE** | UserController search/update/delete với Pageable |
| **FR-06** | Vấn tin số dư tài khoản | 10 | ✅ **DONE** | GET /api/v1/customer/accounts (myAccounts) |
| **FR-07** | Chuyển tiền (Nội bộ / Liên ngân hàng) | 5 | ✅ **DONE** | POST /api/v1/customer/transactions/transfer |
| **FR-08** | Xem sao kê lịch sử giao dịch | 5 | ✅ **DONE** | GET /api/v1/customer/accounts/{id}/statements |
| **FR-09** | Phê duyệt hồ sơ định danh (eKYC) | 5 | ✅ **DONE** | GET/PUT /api/v1/staff/kyc endpoint |
| **FR-10** | Đổi mã PIN / Quên mật khẩu | 5 | ⚠️ **PARTIAL** | Đổi PIN ✅, Quên mật khẩu ❌ |
| | | **60** | | |
| **FR-11 - AF1** | Ghi log thời gian thực hiện cho tất cả chức năng | 10 | ⚠️ **PARTIAL** | AOP TransactionAuditAspect chỉ log TRANSFER, cần expand |
| **FR-12 - AF2** | Unit test (tối thiểu 10: 5 service + 5 controller) | 20 | ❌ **NOT DONE** | Chỉ có 1 default test (contextLoads), cần thêm 10+ tests |
| **FR-13 - AF3** | Redis cho TokenBlacklist thay vì DB | 10 | ❌ **NOT DONE** | Hiện dùng DB, cần migrate sang Redis |
| | **Advanced Features** | **40** | **27%** | |

---

## ✅ Các Tính Năng Đã Hoàn Thành

### FR-01: Đăng Nhập (Login)
- **Endpoint:** `POST /api/v1/auth/login`
- **Xác thực:** Spring Security + JWT
- **Request:** `LoginRequest { username, password }`
- **Response:** `JWTResponse { accessToken, refreshToken, username, email }`
- **Status Code:** 200 OK
- **File:** `AuthController.java`, `AuthServiceImpl.java`

### FR-02: Refresh Token
- **Endpoint:** `POST /api/v1/auth/refresh`
- **Request:** `RefreshTokenRequest { refreshToken }`
- **Response:** `JWTResponse { accessToken, refreshToken, ... }`
- **Validation:** Check token không revoked, expiry date
- **TTL:** Cấu hình trong `application.properties` (refreshExpirationMillis)
- **File:** `AuthServiceImpl.java`

### FR-03: Logout (Revoke Token)
- **Endpoint:** `POST /api/v1/auth/logout`
- **Header:** `Authorization: Bearer <token>`
- **Action:** Thêm token vào TokenBlackList
- **Check:** JWT filter sẽ check token có trong blacklist không
- **File:** `AuthServiceImpl.java`, `TokenBlackList.java`

### FR-04: Đăng Ký + KYC Upload
- **Register Endpoint:** `POST /api/v1/auth/register`
- **Request:** Tên, email, username, password, số điện thoại, idNumber, fullName, transactionPin
- **Auto-create:** 
  - User entity
  - Account (currency = "VND", accountNumber auto-gen)
  - KycProfile (status = PENDING)
- **Upload KYC:** `POST /api/v1/customer/kyc/upload` (multipart file)
- **File:** `AuthServiceImpl.java`, `CustomerController.java`, `KycService.java`

### FR-05: CRUD User & Phân Trang
- **List:** `GET /api/v1/users?keyword=...&page=0&size=10`
- **Update:** `PUT /api/v1/users/{id}` với body `UserUpdateRequest { phoneNumber, email }`
- **Delete:** `DELETE /api/v1/users/{id}`
- **Pageable:** Dùng Spring Data `Pageable` (page, size, sort)
- **File:** `UserController.java`, `UserService.java`

### FR-06: Vấn Tin Số Dư
- **Endpoint:** `GET /api/v1/customer/accounts`
- **Response:** List `AccountResponse` (mỗi item có balance, currency, accountNumber, status)
- **Auth:** Yêu cầu role CUSTOMER
- **File:** `CustomerController.java`, `AccountService.myAccounts()`

### FR-07: Chuyển Tiền
- **Endpoint:** `POST /api/v1/customer/transactions/transfer`
- **Request:** `TransferRequest { fromAccountId, toAccountId, amount, description, pin }`
- **Validation:**
  - Kiểm tra KYC status = CONFIRMED
  - Account active & belongs to user
  - Đủ balance
  - PIN validation
  - fromAccount ≠ toAccount
- **AOP Logging:** Log success/failure vào AuditLog
- **File:** `TransactionService.java`, `TransactionAuditAspect.java`

### FR-08: Xem Sao Kê / Lịch Sử Giao Dịch
- **Endpoint:** `GET /api/v1/customer/accounts/{accountId}/statements?page=0&size=10`
- **Response:** Page<`StatementResponse`> (transaction list with date, amount, type, description)
- **Pageable:** Y như FR-05
- **File:** `TransactionService.statements()`, `TransactionRepository`

### FR-09: Phê Duyệt KYC
- **List KYC:** `GET /api/v1/staff/kyc?status=PENDING&page=0&size=10`
- **Approve/Reject:** `PUT /api/v1/staff/kyc/{id}/decision`
  - Request: `KycDecisionRequest { status: CONFIRMED/REJECTED }`
  - Update KycProfile.status + verifiedAt
- **Auth:** Role STAFF/ADMIN
- **File:** `StaffController.java`, `KycService.java`

### FR-10: Đổi PIN (DONE), Quên Mật Khẩu (TODO)
- **Change PIN - ✅**
  - **Endpoint:** `PUT /api/v1/customer/accounts/{accountId}/pin`
  - **Request:** `ChangePinRequest { oldPin, newPin, confirmPin }`
  - **Validation:** oldPin match, newPin = confirmPin
  - **File:** `CustomerController.java`, `AccountService.changePin()`
- **Forgot Password - ❌ (Not Yet Implemented)**
  - Cần thêm endpoint reset password (gửi email link)
  - Cần thêm password reset token entity/service

---

## ⚠️ Các Tính Năng Cần Hoàn Thiện / Chưa Làm

### FR-10: Quên Mật Khẩu (Missing)
**Cần implement:**
- Endpoint: `POST /api/v1/auth/forgot-password`
- Endpoint: `POST /api/v1/auth/reset-password`
- Entity: `PasswordResetToken`
- Service: `PasswordResetService`
- Email notification (Spring Mail)

**Effort:** ~4-5 giờ

---

### FR-11: Ghi Log (Partial - 50%)
**Hiện tại:**
- Chỉ log action TRANSFER (success/failure) vào AuditLog table
- AOP TransactionAuditAspect xử lý after success/throw
- Lưu action, status, message, timestamp

**Còn thiếu:**
- Log các action khác: LOGIN, REGISTER, KYC_UPLOAD, KYC_DECIDE, CHANGE_PIN, etc.
- Mỗi action cần thêm @AfterReturning/@AfterThrowing trong aspect

**Cải Thiện:**
- Thêm pointcut cho từng service method
- Ghi log tất cả thông tin bối cảnh (user, timestamp, input, output)
- Có thể thêm @AuditLog annotation trên methods để generic hơn

**Effort:** ~2-3 giờ (nếu manual), ~1 giờ (nếu dùng annotation)

---

### FR-12: Unit Tests (Completely Missing - 0%)
**Cần implement:**
- Minimal 10 tests: 5 service + 5 controller
- Test framework: JUnit 5 + MockMvc + Mockito

**Recommended Tests:**

#### Service Tests (5+)
1. `AuthServiceTest.testLoginSuccess()` ✓
2. `AuthServiceTest.testLoginFailure()` ✓
3. `TransactionServiceTest.testTransferSuccess()` ✓
4. `TransactionServiceTest.testTransferFailure()` ✓
5. `KycServiceTest.testApproveKyc()` ✓

#### Controller Tests (5+)
1. `AuthControllerTest.testLoginEndpoint()` ✓
2. `CustomerControllerTest.testGetMyAccounts()` ✓
3. `CustomerControllerTest.testTransfer()` ✓
4. `StaffControllerTest.testListKyc()` ✓
5. `UserControllerTest.testUpdateUser()` ✓

**Effort:** ~6-8 giờ

---

### FR-13: Redis cho TokenBlacklist (Not Implemented - 0%)
**Hiện tại:**
- TokenBlackList là JPA @Entity, lưu vào MySQL DB
- Mỗi logout thêm 1 row vào token_blacklist table
- JWT filter check token có trong table không

**Vấn Đề:**
- DB query cho mỗi request = bottleneck
- Cần clean up expired tokens (cron job hoặc background task)

**Cải thiện với Redis:**
- Key: `blacklist:<token>`
- Value: TTL = token.expiryDate (Redis auto-expire)
- Set Redis key khi logout
- JWT filter check Redis thay vì DB (O(1) lookup)
- Không cần cron job, Redis tự xóa expired keys

**Implementation:**
1. Add Spring Data Redis dependency
2. Create `TokenBlacklistService` with Redis
3. Update `AuthServiceImpl.logout()` để dùng Redis
4. Update `JwtAuthenticationFilter` để check Redis
5. Keep DB entity cho audit trail (optional)

**Effort:** ~3-4 giờ

---

## 📊 Điểm Số Hiện Tại

| Loại | Điểm | / Tổng | % |
|:---|---:|---:|:---:|
| **Core Features (FR-01 ~ FR-10)** | 55 | 60 | **92%** |
| **Advanced Features (FR-11 ~ FR-13)** | 10 | 40 | **25%** |
| **TỔNG** | **65** | **100** | **65%** |

---

## 🎯 Khuyến Nghị Ưu Tiên

### Ngắn hạn (Day 3-4)
1. **FR-13: Redis TokenBlacklist** (10 điểm, 3-4h)
   - Tác dụng ngay (performance improvement)
   - Dễ implement
   
2. **FR-11: Expand AOP Logging** (5-10 điểm, 2-3h)
   - Thêm log cho mọi action
   - Audit trail đầy đủ

3. **FR-12: Unit Tests** (20 điểm, 6-8h)
   - Tối thiểu 10 tests cơ bản
   - Có thể chia nhỏ: 5 service + 5 controller

### Trung hạn
4. **FR-10: Quên Mật Khẩu** (bổ sung, 4-5h)
   - Email notification
   - Password reset token flow

---

## 📝 Hướng Dẫn Chi Tiết Từng Bước

### Step 1: Redis TokenBlacklist
1. Add dependency (spring-boot-starter-data-redis)
2. Tạo `TokenBlacklistRedisService`
3. Update `AuthServiceImpl.logout()` để dùng Redis
4. Update `JwtAuthenticationFilter` để check Redis
5. Test: Logout & try use old token → 401 Unauthorized

### Step 2: Expand AOP Logging
1. Update `TransactionAuditAspect` để cover tất cả services
2. Hoặc tạo generic `@AuditLog` annotation + handler
3. Log pointcut cho: register, login, kyc_upload, kyc_decide, change_pin
4. Test: Các action đều có log trong AuditLog table

### Step 3: Unit Tests
1. Tạo thư mục `src/test/java/ra/project/rikkei_bank_project/`
   - `service/` (5 test classes)
   - `controller/` (5 test classes)
2. Thêm test dependencies: spring-boot-starter-test, mockito
3. Viết từng test class (xem template bên dưới)
4. Run: `./gradlew.bat test`

---

## 🔄 Test Template

### AuthServiceTest.java
```java
@SpringBootTest
class AuthServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private AuthenticationManager authenticationManager;
    @InjectMocks private AuthServiceImpl authService;
    
    @Test
    void testLoginSuccess() {
        // Arrange: mock user
        User user = User.builder().username("user1").build();
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        
        // Act
        JWTResponse response = authService.login(
            new LoginRequest("user1", "pass"));
        
        // Assert
        assertNotNull(response.getAccessToken());
        assertEquals("user1", response.getUsername());
    }
}
```

### AuthControllerTest.java
```java
@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {
    @Autowired private MockMvc mockMvc;
    @Mock private AuthService authService;
    
    @Test
    void testLoginEndpoint() throws Exception {
        // Arrange: mock service
        JWTResponse jwtResponse = JWTResponse.builder()
            .accessToken("token123")
            .build();
        when(authService.login(any())).thenReturn(jwtResponse);
        
        // Act & Assert
        mockMvc.perform(post("/api/v1/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"username\":\"user1\",\"password\":\"pass\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }
}
```

---

## 📞 Tóm Tắt Hành Động Đề Xuất

Bạn muốn tôi ưu tiên implement đâu trước?

1. **🔴 URGENT:** Redis TokenBlacklist (FR-13) - 10 pts, 3-4h
2. **🟡 HIGH:** Expand AOP Logging (FR-11) - 5-10 pts, 2-3h  
3. **🟠 MEDIUM:** Unit Tests (FR-12) - 20 pts, 6-8h
4. **🟢 LOW:** Quên Mật Khẩu (FR-10) - 5 pts, 4-5h

Hay bạn muốn tôi:
- [ ] Implement tất cả 4 tasks trên (estimate: 15-20h)
- [ ] Ưu tiên top 3 tasks (estimate: 11-15h)
- [ ] Focus vào 1 task (bạn chọn cái nào)

**Bạn chọn cách nào?**

