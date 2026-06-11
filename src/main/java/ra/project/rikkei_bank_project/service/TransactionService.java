package ra.project.rikkei_bank_project.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ra.project.rikkei_bank_project.model.dto.request.TransferRequest;
import ra.project.rikkei_bank_project.model.dto.response.StatementResponse;
import ra.project.rikkei_bank_project.model.dto.response.TransactionResponse;

public interface TransactionService {
    TransactionResponse transfer(TransferRequest request);

    Page<StatementResponse> statements(Long accountId, Pageable pageable);
}
