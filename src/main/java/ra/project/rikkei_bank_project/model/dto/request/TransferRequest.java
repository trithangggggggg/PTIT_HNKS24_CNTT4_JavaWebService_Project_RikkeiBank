package ra.project.rikkei_bank_project.model.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class TransferRequest {
    @NotNull
    private Long fromAccountId;

    @NotNull
    private String  toAccountNumber;

    @NotNull
    @DecimalMin("1.00")
    private BigDecimal amount;

    private String description;

    @NotBlank
    private String transactionPin;
}

