package dev.finance.openbanking.domain.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class LoginRequest {

    @Schema(description = "가입한 사용자 아이디", example = "hihi")
    @NotBlank
    private String loginId;

    @Schema(description = "사용자 비밀번호")
    @NotBlank
    private String password;
}