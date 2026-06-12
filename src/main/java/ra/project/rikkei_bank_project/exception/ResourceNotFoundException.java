package ra.project.rikkei_bank_project.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception được ném khi không tìm thấy resource (user, account, transaction...)
 * Trả về HTTP 404 NOT_FOUND
 */
public class ResourceNotFoundException extends BusinessException {
    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
