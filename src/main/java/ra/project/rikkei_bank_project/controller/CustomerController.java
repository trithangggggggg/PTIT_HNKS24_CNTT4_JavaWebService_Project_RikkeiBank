package ra.project.rikkei_bank_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ra.project.rikkei_bank_project.model.dto.request.ChangePinRequest;
import ra.project.rikkei_bank_project.model.dto.request.TransferRequest;
import ra.project.rikkei_bank_project.model.dto.response.AccountResponse;
import ra.project.rikkei_bank_project.model.dto.response.ApiDataResponse;
import ra.project.rikkei_bank_project.model.dto.response.KycResponse;
import ra.project.rikkei_bank_project.model.dto.response.StatementResponse;
import ra.project.rikkei_bank_project.model.dto.response.TransactionResponse;
import ra.project.rikkei_bank_project.service.AccountService;
import ra.project.rikkei_bank_project.service.KycService;
import ra.project.rikkei_bank_project.service.TransactionService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customer")
@RequiredArgsConstructor
public class CustomerController {
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final KycService kycService;

    @GetMapping("/accounts")
    public ResponseEntity<ApiDataResponse<List<AccountResponse>>> myAccounts() {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Lấy danh sách tài khoản thành công",
                accountService.myAccounts(),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PutMapping("/accounts/{accountId}/pin")
    public ResponseEntity<ApiDataResponse<AccountResponse>> changePin(
            @PathVariable Long accountId,
            @Valid @RequestBody ChangePinRequest request) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Đổi mã PIN thành công",
                accountService.changePin(accountId, request),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/transactions/transfer")
    public ResponseEntity<ApiDataResponse<TransactionResponse>> transfer(
            @Valid @RequestBody TransferRequest request) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Chuyển tiền thành công",
                transactionService.transfer(request),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @GetMapping("/accounts/{accountId}/statements")
    public ResponseEntity<ApiDataResponse<Page<StatementResponse>>> statements(
            @PathVariable Long accountId,
            Pageable pageable) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Lấy sao kê giao dịch thành công",
                transactionService.statements(accountId, pageable),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/kyc/upload")
    public ResponseEntity<ApiDataResponse<KycResponse>> uploadKyc(
            @RequestParam("front") MultipartFile front,
            @RequestParam("back") MultipartFile back) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Tải hồ sơ eKYC thành công",
                kycService.upload(front, back),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }
}
