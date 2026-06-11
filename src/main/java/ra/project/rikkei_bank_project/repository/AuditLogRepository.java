package ra.project.rikkei_bank_project.repository;

import ra.project.rikkei_bank_project.model.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
