package ra.project.rikkei_bank_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ra.project.rikkei_bank_project.model.dto.request.ForgotPasswordRequest;
import ra.project.rikkei_bank_project.model.dto.request.LoginRequest;
import ra.project.rikkei_bank_project.model.dto.request.RefreshTokenRequest;
import ra.project.rikkei_bank_project.model.dto.request.RegisterRequest;
import ra.project.rikkei_bank_project.model.dto.response.ApiDataResponse;
import ra.project.rikkei_bank_project.model.dto.response.JWTResponse;
import ra.project.rikkei_bank_project.service.AuthService;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiDataResponse<JWTResponse>> login(@Valid @RequestBody LoginRequest request) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Đăng nhập thành công",
                authService.login(request),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/register")
    public ResponseEntity<ApiDataResponse<JWTResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Đăng ký tài khoản thành công",
                authService.register(request),
                null,
                HttpStatus.CREATED
        ), HttpStatus.CREATED);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiDataResponse<JWTResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Refresh token thành công",
                authService.refresh(request),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiDataResponse<?>> logout(@RequestHeader("Authorization") String authorizationHeader) {
        authService.logout(authorizationHeader);
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Đăng xuất thành công",
                null,
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiDataResponse<Void>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Đặt lại mật khẩu thành công",
                null,
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }
}
