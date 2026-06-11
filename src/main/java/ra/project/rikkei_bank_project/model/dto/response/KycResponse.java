package ra.project.rikkei_bank_project.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ra.project.rikkei_bank_project.model.entity.enums.Status;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class KycResponse {
    private Long id;
    private String fullName;
    private String idNumber;
    private String documentUrl;
    private String idCardFrontUrl;
    private String idCardBackUrl;
    private Status status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

