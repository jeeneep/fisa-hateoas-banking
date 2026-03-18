package dev.finance.openbanking.domain.auth.controller;

import dev.finance.openbanking.domain.auth.dto.LoginRequest;
import dev.finance.openbanking.domain.auth.dto.SignupRequest;
import dev.finance.openbanking.domain.auth.dto.SignupResponse;
import dev.finance.openbanking.domain.auth.dto.TokenResponse;
import dev.finance.openbanking.domain.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.finance.openbanking.domain.account.controller.AccountController;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "1. Auth API", description = "회원가입 및 JWT 토큰 발급(로그인) API")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // 회원가입 API
    @Operation(summary = "신규 회원가입", description = "아이디, 비밀번호, 이름을 입력받아 새로운 사용자를 등록합니다. 비밀번호는 암호화되어 저장됩니다.")
    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(@Valid @RequestBody SignupRequest request) {
        authService.signup(request);

        SignupResponse response = new SignupResponse(request.getLoginId());

        String selfUri = linkTo(methodOn(AuthController.class).signup(request)).toString();
        response.addLink("self", selfUri, "POST");

        String loginUri = linkTo(methodOn(AuthController.class).login(null)).toString();
        response.addLink("login", loginUri, "POST");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 로그인 API
    @Operation(summary = "로그인 및 토큰 발급", description = "가입된 정보로 인증을 수행하고, 성공 시 다른 API 호출에 필요한 JWT 토큰(Bearer)을 반환합니다.")
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        TokenResponse response = authService.login(request);

        String selfUri = linkTo(methodOn(AuthController.class).login(request)).toString();
        response.addLink("self", selfUri, "POST");

        String createAccountUri = linkTo(methodOn(AccountController.class).createAccount(null)).toString();
        response.addLink("create-account", createAccountUri, "POST");

        String getMyAccountsUri = linkTo(methodOn(AccountController.class).getMyAccounts()).toString();
        response.addLink("get-my-accounts", getMyAccountsUri, "GET");

        return ResponseEntity.ok(response);
    }
}