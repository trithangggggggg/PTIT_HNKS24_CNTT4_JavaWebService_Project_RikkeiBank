package ra.project.rikkei_bank_project.repository;

import ra.project.rikkei_bank_project.model.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    boolean existsByTransactionCode(String transactionCode);

    @Query("""
            select t from BankTransaction t
            where t.fromAccount.id = :accountId or t.toAccount.id = :accountId
            order by t.createdAt desc
            """)
    Page<Transaction> findStatements(Long accountId, Pageable pageable);


}
