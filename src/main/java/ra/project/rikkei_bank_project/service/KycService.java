package ra.project.rikkei_bank_project.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import ra.project.rikkei_bank_project.model.dto.request.KycDecisionRequest;
import ra.project.rikkei_bank_project.model.dto.response.KycResponse;
import ra.project.rikkei_bank_project.model.entity.enums.Status;

public interface KycService {
    KycResponse upload(MultipartFile frontFile, MultipartFile backFile);

    Page<KycResponse> list(Status status, Pageable pageable);

    KycResponse decide(Long id, KycDecisionRequest request);
}
