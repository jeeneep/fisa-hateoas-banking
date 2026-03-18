package dev.finance.openbanking.domain.auth.dto;

import dev.finance.openbanking.global.common.BaseResponse;
import lombok.Getter;

@Getter
public class TokenResponse extends BaseResponse {
    private String token;

    public TokenResponse(String token) {
        this.token = token;
    }
}