package ra.project.rikkei_bank_project.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ra.project.rikkei_bank_project.model.entity.enums.Status;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class KycDecisionRequest {

    @NotNull
    private Status status;

    // lí do từ chối (nếu có)
    private String rejectionReason;
}

