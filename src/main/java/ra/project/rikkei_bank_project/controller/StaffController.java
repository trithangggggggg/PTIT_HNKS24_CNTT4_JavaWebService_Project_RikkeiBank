package ra.project.rikkei_bank_project.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ra.project.rikkei_bank_project.model.dto.request.KycDecisionRequest;
import ra.project.rikkei_bank_project.model.dto.response.ApiDataResponse;
import ra.project.rikkei_bank_project.model.dto.response.KycResponse;
import ra.project.rikkei_bank_project.model.entity.enums.Status;
import ra.project.rikkei_bank_project.service.KycService;

@RestController
@RequestMapping("/api/v1/staff")
@RequiredArgsConstructor
public class StaffController {
    private final KycService kycService;

    @GetMapping("/kyc")
    public ResponseEntity<ApiDataResponse<Page<KycResponse>>> listKyc(
            @RequestParam(required = false) Status status,
            Pageable pageable) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Lấy danh sách hồ sơ eKYC thành công",
                kycService.list(status, pageable),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PutMapping("/kyc/{id}/decision")
    public ResponseEntity<ApiDataResponse<KycResponse>> decide(
            @PathVariable Long id,
            @Valid @RequestBody KycDecisionRequest request) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Quyết định phê duyệt hồ sơ thành công",
                kycService.decide(id, request),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }
}
