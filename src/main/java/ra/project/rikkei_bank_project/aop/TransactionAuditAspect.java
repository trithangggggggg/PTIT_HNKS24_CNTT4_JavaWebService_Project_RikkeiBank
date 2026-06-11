package ra.project.rikkei_bank_project.aop;

import ra.project.rikkei_bank_project.model.entity.AuditLog;
import ra.project.rikkei_bank_project.repository.AuditLogRepository;
import ra.project.rikkei_bank_project.model.dto.request.TransferRequest;
import ra.project.rikkei_bank_project.model.dto.response.TransactionResponse;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class TransactionAuditAspect {
    private final AuditLogRepository auditLogRepository;

    public TransactionAuditAspect(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @AfterReturning(pointcut = "execution(* ra.project.rikkei_bank_project.service.TransactionService.transfer(..)) && args(request)",
            returning = "response")
    public void logSuccess(TransferRequest request, TransactionResponse response) {
        auditLogRepository.save(AuditLog.builder()
                .action("TRANSFER")
                .status("SUCCESS")
                .message("[AUDIT] Account " + response.getFromAccountNumber()
                        + " transferred " + response.getAmount()
                        + " to Account " + response.getToAccountNumber())
                .build());
    }

    @AfterThrowing(pointcut = "execution(* ra.project.rikkei_bank_project.service.TransactionService.transfer(..)) && args(request)",
            throwing = "ex")
    public void logFailure(TransferRequest request, Throwable ex) {
        auditLogRepository.save(AuditLog.builder()
                .action("TRANSFER")
                .status("FAILED")
                .message("[AUDIT] Account " + request.getFromAccountId()
                        + " failed to transfer " + request.getAmount()
                        + " to Account " + request.getToAccountNumber()
                        + ": " + ex.getMessage())
                .build());
    }
}
