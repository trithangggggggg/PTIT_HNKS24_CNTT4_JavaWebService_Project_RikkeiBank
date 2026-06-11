package ra.project.rikkei_bank_project.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import ra.project.rikkei_bank_project.exception.BusinessException;
import ra.project.rikkei_bank_project.model.dto.request.ForgotPasswordRequest;
import ra.project.rikkei_bank_project.model.dto.request.LoginRequest;
import ra.project.rikkei_bank_project.model.dto.request.RefreshTokenRequest;
import ra.project.rikkei_bank_project.model.dto.request.RegisterRequest;
import ra.project.rikkei_bank_project.model.dto.response.JWTResponse;
import ra.project.rikkei_bank_project.model.entity.Account;
import ra.project.rikkei_bank_project.model.entity.KycProfile;
import ra.project.rikkei_bank_project.model.entity.RefreshToken;
import ra.project.rikkei_bank_project.model.entity.Role;
import ra.project.rikkei_bank_project.model.entity.TokenBlackList;
import ra.project.rikkei_bank_project.model.entity.User;
import ra.project.rikkei_bank_project.model.entity.enums.Status;
import ra.project.rikkei_bank_project.repository.AccountRepository;
import ra.project.rikkei_bank_project.repository.KycProfileRepository;
import ra.project.rikkei_bank_project.repository.RefreshTokenRepository;
import ra.project.rikkei_bank_project.repository.RoleRepository;
import ra.project.rikkei_bank_project.repository.TokenBlackListRepository;
import ra.project.rikkei_bank_project.repository.UserRepository;
import ra.project.rikkei_bank_project.security.CustomUserDetails;
import ra.project.rikkei_bank_project.security.JwtService;
import ra.project.rikkei_bank_project.service.AuthService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AccountRepository accountRepository;
    private final KycProfileRepository kycProfileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlackListRepository tokenBlackListRepository;
    private final PasswordEncoder passwordEncoder;
    @Value("${application.security.jwt.refresh-token.expiration}")
    private long refreshExpirationMillis;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public JWTResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("User not found", HttpStatus.UNAUTHORIZED));
        return issueTokens(user);
    }

    @Override
    @Transactional
    public JWTResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username already exists", HttpStatus.CONFLICT);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists", HttpStatus.CONFLICT);
        }

        Role role = roleRepository.findByName("CUSTOMER")
                .orElseGet(() -> roleRepository.save(Role.builder().name("CUSTOMER").description("Customer").build()));
        User user = userRepository.save(User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .role(role)
                .build());
        accountRepository.save(Account.builder()
                .accountNumber(generateAccountNumber())
                .currency("VND")
                .transactionPin(passwordEncoder.encode(request.getTransactionPin()))
                .user(user)
                .build());
        kycProfileRepository.save(KycProfile.builder()
                .user(user)
                .fullName(request.getFullName())
                .idNumber(request.getIdNumber())
                .status(Status.PENDING)
                .build());
        return issueTokens(user);
    }

    @Override
    @Transactional
    public JWTResponse refresh(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new BusinessException("Refresh token invalid", HttpStatus.UNAUTHORIZED));
        if (Boolean.TRUE.equals(refreshToken.getRevoked()) || refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new BusinessException("Refresh token expired or revoked", HttpStatus.UNAUTHORIZED);
        }
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);
        return issueTokens(refreshToken.getUser());
    }

    @Override
    @Transactional
    public void logout(String authorizationHeader) {
        String token = extractBearer(authorizationHeader);
        User user = userRepository.findByUsername(jwtService.extractUsername(token))
                .orElseThrow(() -> new BusinessException("User not found", HttpStatus.UNAUTHORIZED));
        tokenBlackListRepository.save(TokenBlackList.builder()
                .accessToken(token)
                .expiryAt(LocalDateTime.ofInstant(jwtService.extractExpiration(token), java.time.ZoneId.systemDefault()))
                .user(user)
                .build());
    }

    private JWTResponse issueTokens(User user) {
        CustomUserDetails userDetails = new CustomUserDetails(user);
        String accessToken = jwtService.generateToken(userDetails);
        String refreshTokenValue = generateSecureToken();
        refreshTokenRepository.save(RefreshToken.builder()
                .token(refreshTokenValue)
                .expiryDate(Instant.now().plusMillis(refreshExpirationMillis))
                .user(user)
                .build());
        return JWTResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenValue)
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }

    private String extractBearer(String header) {
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BusinessException("Missing access token", HttpStatus.UNAUTHORIZED);
        }
        return header.substring(7);
    }

    private String generateSecureToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "9704" + (1000000000L + Math.abs(secureRandom.nextLong() % 9000000000L));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("Mật khẩu xác nhận không khớp", HttpStatus.BAD_REQUEST);
        }
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BusinessException("Email không tồn tại", HttpStatus.NOT_FOUND));
        if (!user.getPhoneNumber().equals(request.getPhoneNumber())) {
            throw new BusinessException("Số điện thoại không khớp", HttpStatus.BAD_REQUEST);
        }
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new BusinessException("Tài khoản đã bị khóa", HttpStatus.FORBIDDEN);
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}

