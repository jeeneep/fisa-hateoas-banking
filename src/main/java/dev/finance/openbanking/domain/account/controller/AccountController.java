package dev.finance.openbanking.domain.account.controller;

import dev.finance.openbanking.domain.account.dto.AccountCreateRequest;
import dev.finance.openbanking.domain.account.dto.AccountResponse;
import dev.finance.openbanking.domain.account.dto.DepositRequest;
import dev.finance.openbanking.domain.account.service.AccountService;
import dev.finance.openbanking.domain.transfer.controller.TransferController;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Account API", description = "오픈뱅킹 계좌 개설, 조회, 해지 및 입금 처리 API")
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @Operation(summary = "신규 계좌 개설", description = "사용자의 실명, 은행코드, 계좌번호를 입력받아 새로운 오픈뱅킹 계좌(24자리 핀테크이용번호)를 등록합니다.")
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountCreateRequest request) {
        AccountResponse response = accountService.createAccount(request);
        String fintechNum = response.getFintechUseNum();

        // 자기 자신 조회
        String selfUri = linkTo(methodOn(AccountController.class).getAccount(fintechNum)).toString();
        response.addLink("self", selfUri, "GET");

        // 동적 이체 링크
        String transferUri = linkTo(methodOn(TransferController.class).createTransfer(null)).toString();
        response.addLink("transfer", transferUri, "POST");

        // 입금 링크
        String depositUri = linkTo(methodOn(AccountController.class).deposit(fintechNum, null)).toString();
        response.addLink("deposit", depositUri, "POST");

        // 삭제 링크
        String deleteUri = linkTo(methodOn(AccountController.class).deleteAccount(fintechNum)).toString();
        response.addLink("delete-account", deleteUri, "DELETE");

        // 내 전체 계좌 조회 링크
        String myAccountsUri = linkTo(methodOn(AccountController.class).getMyAccounts()).toString();
        response.addLink("get-my-accounts", myAccountsUri, "GET");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "단건 계좌 상세 조회", description = "핀테크이용번호를 통해 특정 계좌의 잔액, 은행명, 마스킹된 계좌번호 및 상태를 조회합니다.")
    @GetMapping("/{fintechUseNum}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable String fintechUseNum) {
        AccountResponse response = accountService.getAccount(fintechUseNum);

        String selfUri = linkTo(methodOn(AccountController.class).getAccount(fintechUseNum)).toString();
        response.addLink("self", selfUri, "GET");

        if ("ACTIVE".equals(response.getStatus())) {
            String transferUri = linkTo(methodOn(TransferController.class).createTransfer(null)).toString();
            response.addLink("transfer", transferUri, "POST");

            String depositUri = linkTo(methodOn(AccountController.class).deposit(fintechUseNum, null)).toString();
            response.addLink("deposit", depositUri, "POST");

            if (response.getBalance() == 0L) {
                String deleteUri = linkTo(methodOn(AccountController.class).deleteAccount(fintechUseNum)).toString();
                response.addLink("delete-account", deleteUri, "DELETE");
            }
        }

        String myAccountsUri = linkTo(methodOn(AccountController.class).getMyAccounts()).toString();
        response.addLink("get-my-accounts", myAccountsUri, "GET");

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "계좌 해지 (Soft Delete)", description = "계좌 잔액이 0원일 경우에만 해지가 가능하며, 원장 보존을 위해 물리적 삭제 대신 상태값을 CLOSED로 변경합니다.")
    @DeleteMapping("/{fintechUseNum}")
    public ResponseEntity<Void> deleteAccount(@PathVariable String fintechUseNum) {
        accountService.deleteAccount(fintechUseNum);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "계좌 입금", description = "특정 계좌의 잔액을 증가시킵니다.")
    @PostMapping("/{fintechUseNum}/deposit")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable String fintechUseNum,
            @Valid @RequestBody DepositRequest request) {
        accountService.deposit(fintechUseNum, request.getAmount());
        return getAccount(fintechUseNum);
    }
    @Operation(summary = "내 전체 계좌 목록 조회", description = "현재 로그인한(토큰을 가진) 유저 명의로 등록된 모든 활성/비활성 계좌 목록을 반환합니다.")
    @GetMapping("/me")
    public ResponseEntity<List<AccountResponse>> getMyAccounts() {
        List<AccountResponse> responses = accountService.getMyAccounts();
        responses.forEach(response -> {
            String selfUri = linkTo(methodOn(AccountController.class).getAccount(response.getFintechUseNum())).toString();
            response.addLink("self", selfUri, "GET");
        });
        return ResponseEntity.ok(responses);
    }
}