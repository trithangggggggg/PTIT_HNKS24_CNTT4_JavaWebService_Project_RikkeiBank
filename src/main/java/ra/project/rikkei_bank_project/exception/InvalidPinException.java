package ra.project.rikkei_bank_project.exception;

import org.springframework.http.HttpStatus;

public class InvalidPinException extends BusinessException {
    public InvalidPinException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
