package ra.project.rikkei_bank_project.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ra.project.rikkei_bank_project.exception.BusinessException;
import ra.project.rikkei_bank_project.exception.ResourceNotFoundException;
import ra.project.rikkei_bank_project.model.dto.request.KycDecisionRequest;
import ra.project.rikkei_bank_project.model.dto.response.KycResponse;
import ra.project.rikkei_bank_project.model.entity.KycProfile;
import ra.project.rikkei_bank_project.model.entity.User;
import ra.project.rikkei_bank_project.model.entity.enums.Status;
import ra.project.rikkei_bank_project.repository.KycProfileRepository;
import ra.project.rikkei_bank_project.repository.UserRepository;
import ra.project.rikkei_bank_project.service.CurrentUserService;
import ra.project.rikkei_bank_project.service.CloudinaryService;
import ra.project.rikkei_bank_project.service.KycService;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class KycServiceImpl implements KycService {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private final KycProfileRepository kycProfileRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional
    public KycResponse upload(MultipartFile frontFile, MultipartFile backFile) {

        if (frontFile.isEmpty() || !ALLOWED_TYPES.contains(frontFile.getContentType())) {
            throw new BusinessException("Invalid front image file", HttpStatus.BAD_REQUEST);
        }

        if (backFile.isEmpty() || !ALLOWED_TYPES.contains(backFile.getContentType())) {
            throw new BusinessException("Invalid back image file", HttpStatus.BAD_REQUEST);
        }

        User user = currentUserService.getCurrentUser();

        KycProfile profile = kycProfileRepository.findByUser(user)
                .orElse(KycProfile.builder()
                        .user(user)
                        .status(Status.PENDING)
                        .build());

        // Không cho upload lại khi đã xác thực thành công
        if (profile.getStatus() == Status.CONFIRM) {
            throw new BusinessException(
                    "KYC has already been approved",
                    HttpStatus.BAD_REQUEST
            );
        }

        String frontUrl = cloudinaryService.uploadFile(frontFile, "kyc");
        String backUrl = cloudinaryService.uploadFile(backFile, "kyc");

        profile.setIdCardFrontUrl(frontUrl);
        profile.setIdCardBackUrl(backUrl);
        profile.setStatus(Status.PENDING);

        // xóa dữ liệu cũ nếu trước đó từng bị từ chối
        profile.setRejectionReason(null);
        profile.setVerifiedAt(null);

        return toResponse(kycProfileRepository.save(profile));
    }

    @Override
    public Page<KycResponse> list(Status status, Pageable pageable) {
        Page<KycProfile> page = status == null
                ? kycProfileRepository.findAll(pageable)
                : kycProfileRepository.findByStatus(status, pageable);
        return page.map(this::toResponse);
    }

    @Override
    @Transactional
    public KycResponse decide(Long id, KycDecisionRequest request) {
        KycProfile profile = kycProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("KYC profile not found"));
        if (request.getStatus() == Status.PENDING) {
            throw new BusinessException("Decision must be CONFIRM or REJECT", HttpStatus.BAD_REQUEST);
        }
        if (profile.getStatus() != Status.PENDING) {
            throw new BusinessException(
                    "KYC profile has already been processed",
                    HttpStatus.BAD_REQUEST
            );
        }
        profile.setStatus(request.getStatus());
        profile.setVerifiedAt(LocalDateTime.now());

        if (request.getStatus() == Status.REJECT) {
            profile.setRejectionReason(request.getRejectionReason());
        }

        User user = profile.getUser();
        user.setIsKyc(request.getStatus() == Status.CONFIRM);

        userRepository.save(user);

        return toResponse(kycProfileRepository.save(profile));
    }

    private KycResponse toResponse(KycProfile profile) {
        return KycResponse.builder()
                .id(profile.getId())
                .fullName(profile.getFullName())
                .idNumber(profile.getIdNumber())
                .documentUrl(profile.getIdCardFrontUrl())
                .idCardFrontUrl(profile.getIdCardFrontUrl())
                .idCardBackUrl(profile.getIdCardBackUrl())
                .status(profile.getStatus())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getVerifiedAt())
                .build();
    }
}

