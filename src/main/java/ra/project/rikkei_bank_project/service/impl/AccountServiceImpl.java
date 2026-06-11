package ra.project.rikkei_bank_project.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ra.project.rikkei_bank_project.exception.BusinessException;
import ra.project.rikkei_bank_project.exception.InvalidPinException;
import ra.project.rikkei_bank_project.exception.ResourceNotFoundException;
import ra.project.rikkei_bank_project.model.dto.request.ChangePinRequest;
import ra.project.rikkei_bank_project.model.dto.request.CreateAccountRequest;
import ra.project.rikkei_bank_project.model.dto.response.AccountResponse;
import ra.project.rikkei_bank_project.model.dto.response.BalanceResponse;
import ra.project.rikkei_bank_project.model.entity.Account;
import ra.project.rikkei_bank_project.model.entity.User;
import ra.project.rikkei_bank_project.repository.AccountRepository;
import ra.project.rikkei_bank_project.repository.UserRepository;
import ra.project.rikkei_bank_project.service.AccountService;
import ra.project.rikkei_bank_project.service.CurrentUserService;

import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public List<AccountResponse> myAccounts() {
        return accountRepository.findByUser(currentUserService.getCurrentUser()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        User user = currentUserService.getCurrentUser();
        if (!Boolean.TRUE.equals(user.getIsKyc())) {
            throw new BusinessException("User has not completed KYC", HttpStatus.CONFLICT);
        }
        Account account = accountRepository.save(Account.builder()
                .accountNumber(generateAccountNumber())
                .currency(request.getCurrency() == null ? "VND" : request.getCurrency())
                .user(user)
                .build());
        return toResponse(account);
    }

    @Override
    @Transactional
    public AccountResponse changePin(Long accountId, ChangePinRequest request) {
        User user = currentUserService.getCurrentUser();
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        if (!account.getUser().getId().equals(user.getId())) {
            throw new BusinessException("Account does not belong to current user", HttpStatus.FORBIDDEN);
        }
        if (!passwordEncoder.matches(request.getOldPin(), account.getTransactionPin())) {
            throw new InvalidPinException("Invalid transaction PIN");
        }
        account.setTransactionPin(passwordEncoder.encode(request.getNewPin()));
        return toResponse(accountRepository.save(account));
    }

    public AccountResponse toResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .currency(account.getCurrency())
                .active(account.getActive())
                .createdAt(account.getCreatedAt())
                .build();
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "9704" + (1000000000L + Math.abs(secureRandom.nextLong() % 9000000000L));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    @Override
    public BalanceResponse getBalance(Long userId, String accountNumber) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (!account.getUser().getId().equals(userId)) {
            throw new BusinessException("Account does not belong to specified user", HttpStatus.BAD_REQUEST);
        }

        return BalanceResponse.builder()
                .accountNumber(account.getAccountNumber())
                .accountType("PAYMENT")
                .currency(account.getCurrency() != null ? account.getCurrency() : "VND")
                .actualBalance(account.getBalance())
                .availableBalance(account.getBalance())
                .holdAmount(java.math.BigDecimal.ZERO)
                .lastUpdated(account.getUpdatedAt())
                .status(Boolean.TRUE.equals(account.getActive()) ? "ACTIVE" : "INACTIVE")
                .build();
    }
}

