package ra.project.rikkei_bank_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ra.project.rikkei_bank_project.model.dto.request.CreateAccountRequest;
import ra.project.rikkei_bank_project.model.dto.response.AccountResponse;
import ra.project.rikkei_bank_project.model.dto.response.ApiDataResponse;
import ra.project.rikkei_bank_project.model.dto.response.BalanceResponse;
import ra.project.rikkei_bank_project.service.AccountService;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<ApiDataResponse<AccountResponse>> create(@Valid @RequestBody CreateAccountRequest request) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Tạo tài khoản thành công",
                accountService.create(request),
                null,
                HttpStatus.CREATED
        ), HttpStatus.CREATED);
    }

    @GetMapping("/balance")
    public ResponseEntity<ApiDataResponse<BalanceResponse>> getBalance(
            @RequestParam("userId") Long userId,
            @RequestParam("accountNumber") String accountNumber) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Van tin so du tai khoan thanh cong",
                accountService.getBalance(userId, accountNumber),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }
}


