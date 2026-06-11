package ra.project.rikkei_bank_project.service;

import ra.project.rikkei_bank_project.model.dto.request.ChangePinRequest;
import ra.project.rikkei_bank_project.model.dto.request.CreateAccountRequest;
import ra.project.rikkei_bank_project.model.dto.response.AccountResponse;
import ra.project.rikkei_bank_project.model.dto.response.BalanceResponse;

import java.util.List;

public interface AccountService {
    List<AccountResponse> myAccounts();

    AccountResponse create(CreateAccountRequest request);

    AccountResponse changePin(Long accountId, ChangePinRequest request);

    BalanceResponse getBalance(Long userId, String accountNumber);
}
