package ra.project.rikkei_bank_project.aop;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import ra.project.rikkei_bank_project.model.dto.request.ChangePinRequest;
import ra.project.rikkei_bank_project.model.dto.request.ForgotPasswordRequest;
import ra.project.rikkei_bank_project.model.dto.request.LoginRequest;
import ra.project.rikkei_bank_project.model.dto.request.RegisterRequest;
import ra.project.rikkei_bank_project.model.dto.request.TransferRequest;
import ra.project.rikkei_bank_project.model.dto.response.AccountResponse;
import ra.project.rikkei_bank_project.model.dto.response.JWTResponse;
import ra.project.rikkei_bank_project.model.dto.response.KycResponse;
import ra.project.rikkei_bank_project.model.dto.response.TransactionResponse;
import ra.project.rikkei_bank_project.model.entity.AuditLog;
import ra.project.rikkei_bank_project.repository.AuditLogRepository;

@Aspect
@Component
@RequiredArgsConstructor
public class TransactionAuditAspect {

    private final AuditLogRepository auditLogRepository;

    // ==================== TRANSFER ====================
    @Around("execution(* ra.project.rikkei_bank_project.service.TransactionService.transfer(..)) && args(request)")
    public Object aroundTransfer(ProceedingJoinPoint pjp, TransferRequest request) throws Throwable {

        long start = System.currentTimeMillis();
        try {
            TransactionResponse response = (TransactionResponse) pjp.proceed();
            save(
                    "TRANSFER",
                    "SUCCESS",
                    "Tài khoản " + response.getFromAccountNumber()
                            + " chuyển " + response.getAmount()
                            + " VND đến tài khoản "
                            + response.getToAccountNumber(),
                    System.currentTimeMillis() - start
            );
            return response;
        } catch (Throwable ex) {
            save(
                    "TRANSFER",
                    "FAILED",
                    "Tài khoản " + request.getFromAccountId()
                            + " chuyển tiền thất bại ("
                            + request.getAmount()
                            + " VND đến "
                            + request.getToAccountNumber()
                            + "): "
                            + ex.getMessage(),
                    System.currentTimeMillis() - start
            );
            throw ex;
        }
    }

    // ==================== LOGIN ====================

    @Around("execution(* ra.project.rikkei_bank_project.service.AuthService.login(..)) && args(request)")
    public Object aroundLogin(ProceedingJoinPoint pjp, LoginRequest request) throws Throwable {

        long start = System.currentTimeMillis();
        try {
            JWTResponse response = (JWTResponse) pjp.proceed();
            save(
                    "LOGIN",
                    "SUCCESS",
                    "Người dùng " + request.getUsername() + " đăng nhập thành công",
                    System.currentTimeMillis() - start
            );
            return response;
        } catch (Throwable ex) {
            save(
                    "LOGIN",
                    "FAILED",
                    "Người dùng " + request.getUsername()
                            + " đăng nhập thất bại: "
                            + ex.getMessage(),
                    System.currentTimeMillis() - start
            );
            throw ex;
        }
    }

    // ==================== REGISTER ====================

    @Around("execution(* ra.project.rikkei_bank_project.service.AuthService.register(..)) && args(request)")
    public Object aroundRegister(ProceedingJoinPoint pjp, RegisterRequest request) throws Throwable {

        long start = System.currentTimeMillis();
        try {
            JWTResponse response = (JWTResponse) pjp.proceed();
            save(
                    "REGISTER",
                    "SUCCESS",
                    "Người dùng " + request.getUsername() + " đăng ký tài khoản thành công",
                    System.currentTimeMillis() - start
            );
            return response;
        } catch (Throwable ex) {
            save(
                    "REGISTER",
                    "FAILED",
                    "Người dùng " + request.getUsername()
                            + " đăng ký thất bại: "
                            + ex.getMessage(),
                    System.currentTimeMillis() - start
            );
            throw ex;
        }
    }

    // ==================== KYC_UPLOAD ====================

    @Around("execution(* ra.project.rikkei_bank_project.service.KycService.upload(..))")
    public Object aroundKycUpload(ProceedingJoinPoint pjp) throws Throwable {

        long start = System.currentTimeMillis();
        try {
            KycResponse response = (KycResponse) pjp.proceed();
            save(
                    "KYC_UPLOAD",
                    "SUCCESS",
                    "Người dùng tải lên hồ sơ KYC thành công, trạng thái: "
                            + response.getStatus(),
                    System.currentTimeMillis() - start
            );
            return response;
        } catch (Throwable ex) {
            save(
                    "KYC_UPLOAD",
                    "FAILED",
                    "Tải lên hồ sơ KYC thất bại: " + ex.getMessage(),
                    System.currentTimeMillis() - start
            );
            throw ex;
        }
    }

    // ==================== KYC_DECIDE ====================

    @Around("execution(* ra.project.rikkei_bank_project.service.KycService.decide(..)) && args(userId, decision)")
    public Object aroundKycDecide(ProceedingJoinPoint pjp,
                                  Long userId,
                                  String decision) throws Throwable {

        long start = System.currentTimeMillis();
        try {
            Object response = pjp.proceed();
            save(
                    "KYC_DECIDE",
                    "SUCCESS",
                    "Nhân viên duyệt KYC cho userId "
                            + userId
                            + ": "
                            + decision,
                    System.currentTimeMillis() - start
            );
            return response;
        } catch (Throwable ex) {
            save(
                    "KYC_DECIDE",
                    "FAILED",
                    "Duyệt KYC cho userId "
                            + userId
                            + " thất bại: "
                            + ex.getMessage(),
                    System.currentTimeMillis() - start
            );
            throw ex;
        }
    }

    // ==================== CHANGE_PIN ====================

    @Around("execution(* ra.project.rikkei_bank_project.service.AccountService.changePin(..)) && args(accountId, request)")
    public Object aroundChangePin(ProceedingJoinPoint pjp,
                                  Long accountId,
                                  ChangePinRequest request) throws Throwable {

        long start = System.currentTimeMillis();
        try {
            AccountResponse response = (AccountResponse) pjp.proceed();
            save(
                    "CHANGE_PIN",
                    "SUCCESS",
                    "Tài khoản " + accountId + " đổi mã PIN thành công",
                    System.currentTimeMillis() - start
            );
            return response;
        } catch (Throwable ex) {
            save(
                    "CHANGE_PIN",
                    "FAILED",
                    "Tài khoản " + accountId
                            + " đổi mã PIN thất bại: "
                            + ex.getMessage(),
                    System.currentTimeMillis() - start
            );
            throw ex;
        }
    }

    // ==================== FORGOT_PASSWORD ====================

    @Around("execution(* ra.project.rikkei_bank_project.service.AuthService.forgotPassword(..)) && args(request)")
    public Object aroundForgotPassword(ProceedingJoinPoint pjp,
                                       ForgotPasswordRequest request) throws Throwable {

        long start = System.currentTimeMillis();
        try {
            Object response = pjp.proceed();
            save(
                    "FORGOT_PASSWORD",
                    "SUCCESS",
                    "Người dùng " + request.getEmail() + " đặt lại mật khẩu thành công",
                    System.currentTimeMillis() - start
            );
            return response;
        } catch (Throwable ex) {
            save(
                    "FORGOT_PASSWORD",
                    "FAILED",
                    "Người dùng " + request.getEmail()
                            + " đặt lại mật khẩu thất bại: "
                            + ex.getMessage(),
                    System.currentTimeMillis() - start
            );
            throw ex;
        }
    }

    // ==================== HELPER ====================
    private void save(String action, String status,String message,long duration) {
        auditLogRepository.save(
                AuditLog.builder()
                        .action(action)
                        .status(status)
                        .message("[AUDIT] " + message)
                        .duration(duration)
                        .build()
        );
    }
}
