package ra.project.rikkei_bank_project.service;

import ra.project.rikkei_bank_project.model.dto.request.ForgotPasswordRequest;
import ra.project.rikkei_bank_project.model.dto.request.LoginRequest;
import ra.project.rikkei_bank_project.model.dto.request.RefreshTokenRequest;
import ra.project.rikkei_bank_project.model.dto.request.RegisterRequest;
import ra.project.rikkei_bank_project.model.dto.response.JWTResponse;

public interface AuthService {
    JWTResponse login(LoginRequest request);

    JWTResponse register(RegisterRequest request);

    JWTResponse refresh(RefreshTokenRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void logout(String authorizationHeader);
}
