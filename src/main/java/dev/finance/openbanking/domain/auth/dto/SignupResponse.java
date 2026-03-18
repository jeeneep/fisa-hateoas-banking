package dev.finance.openbanking.domain.auth.dto;

import dev.finance.openbanking.global.common.BaseResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SignupResponse extends BaseResponse {
    private String loginId;
}