package ra.project.rikkei_bank_project.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception được ném khi số dư tài khoản không đủ để thực hiện giao dịch
 * Trả về HTTP 409 CONFLICT
 */
public class InsufficientBalanceException extends BusinessException {
    public InsufficientBalanceException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
