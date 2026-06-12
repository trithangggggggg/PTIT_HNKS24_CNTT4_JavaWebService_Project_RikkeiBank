package ra.project.rikkei_bank_project.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception cơ bản cho tất cả lỗi kinh doanh
 * Chứa thông báo lỗi và HTTP status code tương ứng
 */
public class BusinessException extends RuntimeException {
    private final HttpStatus status;

    public BusinessException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    // Trả về HTTP status code để xử lý trong controller
    public HttpStatus getStatus() {
        return status;
    }
}
