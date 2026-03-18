package dev.finance.openbanking.domain.transfer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class TransferRequest {

    @Schema(description = "은행거래고유번호 (이용기관코드 9자리 + U + 난수 9자리 등 총 20자리 고유값)", example = "F123456789U000000001")
    @NotBlank
    @JsonProperty("bank_tran_id")
    private String bankTranId;

    @Schema(description = "돈이 빠져나갈 출금 계좌의 핀테크이용번호 (24자리)", example = "123456789012345678901234")
    @NotBlank
    @JsonProperty("from_fintech_use_num")
    private String fromFintechUseNum;

    @Schema(description = "이체할 금액 (최소 1원 이상)", example = "25000")
    @NotNull(message = "이체 금액은 필수입니다.")
    @Min(value = 1, message = "이체 금액은 1원 이상이어야 합니다.")
    @JsonProperty("tran_amt")
    private Long tranAmt;

    @Schema(description = "돈을 받을 입금 은행의 표준 코드", example = "004")
    @NotBlank
    @JsonProperty("to_bank_code")
    private String toBankCode;

    @Schema(description = "돈을 받을 입금 계좌 번호", example = "0987654321")
    @NotBlank
    @JsonProperty("to_account_num")
    private String toAccountNum;
}