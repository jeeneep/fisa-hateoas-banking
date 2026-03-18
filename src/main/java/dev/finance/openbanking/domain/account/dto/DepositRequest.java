package dev.finance.openbanking.domain.account.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class DepositRequest {

    @Schema(description = "입금할 금액 (최소 1원 이상)", example = "50000")
    @NotNull(message = "입금액을 입력해주세요.")
    @Min(value = 1, message = "입금액은 1원 이상이어야 합니다.")
    private Long amount;
}