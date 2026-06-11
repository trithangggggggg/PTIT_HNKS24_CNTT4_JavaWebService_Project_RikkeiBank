package ra.project.rikkei_bank_project.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.project.rikkei_bank_project.exception.BusinessException;
import ra.project.rikkei_bank_project.exception.InsufficientBalanceException;
import ra.project.rikkei_bank_project.exception.InvalidPinException;
import ra.project.rikkei_bank_project.exception.ResourceNotFoundException;
import ra.project.rikkei_bank_project.model.dto.request.TransferRequest;
import ra.project.rikkei_bank_project.model.dto.response.StatementResponse;
import ra.project.rikkei_bank_project.model.dto.response.TransactionResponse;
import ra.project.rikkei_bank_project.model.entity.Account;
import ra.project.rikkei_bank_project.model.entity.Transaction;
import ra.project.rikkei_bank_project.model.entity.User;
import ra.project.rikkei_bank_project.model.entity.enums.TransactionStatus;
import ra.project.rikkei_bank_project.repository.AccountRepository;
import ra.project.rikkei_bank_project.repository.TransactionRepository;
import ra.project.rikkei_bank_project.service.CurrentUserService;
import ra.project.rikkei_bank_project.service.TransactionService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CurrentUserService currentUserService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TransactionResponse transfer(TransferRequest request) {
//        User currentUser = currentUserService.getCurrentUser();
//
//        Account from = accountRepository.findByUser(currentUser)
//                .stream()
//                .findFirst()
//                .orElseThrow(() ->
//                        new ResourceNotFoundException("Account not found"));


        // Khóa tài khoản nguồn để tránh xung đột khi giao dịch đồng thời
        Account from = accountRepository.findByIdForUpdate(
                        request.getFromAccountId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));
        // Không cho phép chuyển cho chính mình
        if (from.getAccountNumber().equals(request.getToAccountNumber())) {
            throw new BusinessException(
                    "Source and destination accounts must be different",
                    HttpStatus.BAD_REQUEST);
        }
        // Khóa tài khoản đích để tránh xung đột khi giao dịch đồng thời
        Account to = accountRepository.findByAccountNumberForUpdate(
                        request.getToAccountNumber())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Account not found"));
        // Lấy thông tin người dùng hiện tại
        User currentUser = currentUserService.getCurrentUser();

        // Kiểm tra quyền sở hữu tài khoản nguồn
        if (!from.getUser().getId().equals(currentUser.getId())) {
            throw new BusinessException("Source account does not belong to current user", HttpStatus.FORBIDDEN);
        }
        // Chỉ cho phép chuyển tiền khi KYC đã được xác thực
        if (!Boolean.TRUE.equals(currentUser.getIsKyc())) {
            throw new BusinessException("KYC must be confirmed before transferring money", HttpStatus.CONFLICT);
        }
        // Kiểm tra trạng thái tài khoản nguồn và đích
        if (!Boolean.TRUE.equals(from.getActive()) || !Boolean.TRUE.equals(to.getActive())) {
            throw new BusinessException("Account is inactive", HttpStatus.CONFLICT);
        }
        // Xác thực mã PIN giao dịch
        if (!passwordEncoder.matches(request.getTransactionPin(), from.getTransactionPin())) {
            throw new InvalidPinException("Invalid transaction PIN");
        }
        // Kiểm tra số dư tài khoản nguồn
        if (from.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }
        // Cập nhật số dư hai tài khoản
        from.setBalance(from.getBalance().subtract(request.getAmount()));
        to.setBalance(to.getBalance().add(request.getAmount()));
        accountRepository.save(from);
        accountRepository.save(to);

        // Lưu lịch sử giao dịch
        Transaction transaction = transactionRepository.save(Transaction.builder()
                .transactionCode(generateTransactionCode())
                .amount(request.getAmount())
                .description(request.getDescription())
                .status(TransactionStatus.SUCCESS.name())
                .fromAccount(from)
                .toAccount(to)
                .build());
        return toResponse(transaction);
    }

    @Override
    public Page<StatementResponse> statements(Long accountId, Pageable pageable) {
        // Tìm tài khoản cần xem sao kê và kiểm tra quyền sở hữu
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        User currentUser = currentUserService.getCurrentUser();
        if (!account.getUser().getId().equals(currentUser.getId())) {
            throw new BusinessException("Account does not belong to current user", HttpStatus.FORBIDDEN);
        }
        // Lấy danh sách giao dịch của tài khoản và chuyển đổi sang StatementResponse
        return transactionRepository.findStatements(accountId, pageable)
                .map(transaction -> toStatement(transaction, accountId));
    }

    // Chuyển entity Transaction sang TransactionResponse
    private TransactionResponse toResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .fromAccountNumber(transaction.getFromAccount().getAccountNumber())
                .toAccountNumber(transaction.getToAccount().getAccountNumber())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .status(TransactionStatus.valueOf(transaction.getStatus()))
                .createdAt(transaction.getCreatedAt())
                .build();
    }

    // Chuyển entity Transaction sang StatementResponse
    private StatementResponse toStatement(Transaction transaction, Long accountId) {
        String type = transaction.getFromAccount().getId().equals(accountId)
                ? "Giao dịch trừ tiền - DEBIT"
                : "Giao dịch cộng tiền - CREDIT";
        return StatementResponse.builder()
                .id(transaction.getId())
                .accountId(accountId)
                .fromAccountNumber(transaction.getFromAccount().getAccountNumber())
                .toAccountNumber(transaction.getToAccount().getAccountNumber())
                .amount(transaction.getAmount())
                .type(type)
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .build();
    }

    // Sinh mã giao dịch duy nhất
    private String generateTransactionCode() {
        String code;
        do {
            code = "TXN-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        } while (transactionRepository.existsByTransactionCode(code));
        return code;
    }
}

