package dev.finance.openbanking.domain.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class SignupRequest {

    @Schema(description = "로그인 시 사용할 영문/숫자 조합 아이디")
    @NotBlank(message = "아이디를 입력해주세요.")
    private String loginId;

    @Schema(description = "보안을 위한 암호 (BCrypt 암호화 저장)")
    @NotBlank(message = "비밀번호를 입력해주세요.")
    private String password;

    @Schema(description = "사용자의 실명", example = "박OO")
    @NotBlank(message = "이름을 입력해주세요.")
    private String name;
}