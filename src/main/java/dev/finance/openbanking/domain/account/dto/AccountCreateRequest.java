package dev.finance.openbanking.domain.account.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AccountCreateRequest {

    @Schema(description = "오픈뱅킹 계좌를 개설하는 예금주의 실명", example = "박OO")
    @NotBlank
    @JsonProperty("account_holder_name")
    private String accountHolderName;

    @Schema(description = "금융결제원 표준 은행 코드 (088: 신한, 004: 국민, 020: 우리, 081: 하나)", example = "020")
    @NotBlank
    @Size(min = 3, max = 3, message = "은행 코드는 3자리여야 합니다.")
    @JsonProperty("bank_code_std")
    private String bankCodeStd;

    @Schema(description = "하이픈(-)이 없는 10~14자리 숫자 형태의 계좌번호", example = "1002123456789")
    @NotBlank
    @Pattern(regexp = "^[0-9]+$", message = "계좌번호는 숫자만 입력 가능합니다.")
    @JsonProperty("account_num")
    private String accountNum;
}