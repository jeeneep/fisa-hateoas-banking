package dev.finance.openbanking.domain.account.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.finance.openbanking.global.common.BaseResponse;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AccountResponse extends BaseResponse {

    @JsonProperty("fintech_use_num")
    private String fintechUseNum;

    @JsonProperty("bank_name")
    private String bankName;

    @JsonProperty("account_num_masked")
    private String accountNumMasked;

    private Long balance;
    private String status;
}