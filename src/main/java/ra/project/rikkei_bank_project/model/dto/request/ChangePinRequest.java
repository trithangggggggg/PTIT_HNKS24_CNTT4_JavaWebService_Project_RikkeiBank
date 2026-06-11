package ra.project.rikkei_bank_project.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ChangePinRequest {
    @NotBlank
    @Size(min = 4, max = 12)
    private String oldPin;

    @NotBlank
    @Size(min = 4, max = 12)
    private String newPin;
}

