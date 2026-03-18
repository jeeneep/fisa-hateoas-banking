package dev.finance.openbanking.domain.transfer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.finance.openbanking.global.common.BaseResponse;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class TransferResponse extends BaseResponse {
    @JsonProperty("bank_tran_id")
    private String bankTranId;

    @JsonProperty("tran_amt")
    private Long tranAmt;

    @JsonProperty("tran_status")
    private String tranStatus;

    @JsonProperty("tran_dtime")
    private LocalDateTime tranDtime;
}