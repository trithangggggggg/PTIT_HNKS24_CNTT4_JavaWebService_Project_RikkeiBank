package ra.project.rikkei_bank_project.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ra.project.rikkei_bank_project.exception.BusinessException;
import ra.project.rikkei_bank_project.exception.ResourceNotFoundException;
import ra.project.rikkei_bank_project.model.dto.request.UserCreateRequest;
import ra.project.rikkei_bank_project.model.dto.request.UserUpdateRequest;
import ra.project.rikkei_bank_project.model.dto.response.UserResponse;
import ra.project.rikkei_bank_project.model.entity.Account;
import ra.project.rikkei_bank_project.model.entity.KycProfile;
import ra.project.rikkei_bank_project.model.entity.Role;
import ra.project.rikkei_bank_project.model.entity.User;
import ra.project.rikkei_bank_project.model.entity.enums.Status;
import ra.project.rikkei_bank_project.repository.AccountRepository;
import ra.project.rikkei_bank_project.repository.KycProfileRepository;
import ra.project.rikkei_bank_project.repository.RoleRepository;
import ra.project.rikkei_bank_project.repository.UserRepository;
import ra.project.rikkei_bank_project.service.UserService;
import ra.project.rikkei_bank_project.service.CurrentUserService;

import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountRepository accountRepository;
    private final KycProfileRepository kycProfileRepository;
    private final CurrentUserService currentUserService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public Page<UserResponse> search(String keyword, Pageable pageable) {
        return userRepository.searchUsers(keyword, pageable);
    }

    @Override
    public UserResponse getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username already exists", HttpStatus.CONFLICT);
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists", HttpStatus.CONFLICT);
        }

        Role role = roleRepository.findByName(request.getRoleName().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + request.getRoleName()));

        User user = userRepository.save(User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .role(role)
                .build());

        if ("CUSTOMER".equals(role.getName())) {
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
        }

        return toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        // Allow update if current user is ADMIN/STAFF or updating their own profile
        User currentUser = currentUserService.getCurrentUser();
        boolean isStaffOrAdmin = currentUser.getRole() != null && (
                "ADMIN".equals(currentUser.getRole().getName()) || "STAFF".equals(currentUser.getRole().getName())
        );
        if (!isStaffOrAdmin && !currentUser.getId().equals(id)) {
            throw new BusinessException("Forbidden", HttpStatus.FORBIDDEN);
        }
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    @Override
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setIsActive(false);
        userRepository.save(user);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getPhoneNumber(),
                user.getEmail(),
                user.getIsActive(),
                user.getIsKyc(),
                user.getRole().getName(),
                user.getCreatedAt()
        );
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "9704" + (1000000000L + Math.abs(secureRandom.nextLong() % 9000000000L));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
}

