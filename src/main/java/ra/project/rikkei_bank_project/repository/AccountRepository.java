package ra.project.rikkei_bank_project.repository;

import jakarta.persistence.LockModeType;
import ra.project.rikkei_bank_project.model.entity.Account;
import ra.project.rikkei_bank_project.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByUser(User user);

    boolean existsByAccountNumber(String accountNumber);

    Optional<Account> findByAccountNumber(String accountNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select a
            from Account a
            where a.id = :id
            """)
    Optional<Account> findByIdForUpdate(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select a
            from Account a
            where a.accountNumber = :accountNumber
            """)
    Optional<Account> findByAccountNumberForUpdate(String accountNumber);
}