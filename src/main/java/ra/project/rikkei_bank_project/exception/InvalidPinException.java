package ra.project.rikkei_bank_project.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception được ném khi PIN đã nhập không hợp lệ hoặc không khớp
 * Trả về HTTP 400 BAD_REQUEST
 */
public class InvalidPinException extends BusinessException {
    public InvalidPinException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
