package dev.finance.openbanking.domain.transfer.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import dev.finance.openbanking.domain.account.controller.AccountController;
import dev.finance.openbanking.domain.transfer.dto.TransferRequest;
import dev.finance.openbanking.domain.transfer.dto.TransferResponse;
import dev.finance.openbanking.domain.transfer.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "3. Transfer API", description = "오픈뱅킹 계좌 이체 및 거래내역 조회 API")
@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @Operation(summary = "이체 실행 (출금 및 송금)", description = "본인 소유의 출금 계좌에서 타 계좌로 지정한 금액을 이체합니다. 출금 계좌의 잔액이 부족하거나 타인의 계좌일 경우 예외가 발생합니다.")
    @PostMapping
    public ResponseEntity<TransferResponse> createTransfer(@Valid @RequestBody TransferRequest request) {
        TransferResponse response = transferService.executeTransfer(request);

        // 방금 생성한 이체 내역 상세 조회 링크
        String selfUri = linkTo(methodOn(TransferController.class).getTransfer(response.getBankTranId())).toString();
        response.addLink("self", selfUri, "GET");

        // 출금 계좌 잔액 확인 링크
        String checkBalanceUri = linkTo(methodOn(AccountController.class).getAccount(request.getFromFintechUseNum())).toString();
        response.addLink("check-balance", checkBalanceUri, "GET");

        // 내 전체 계좌 목록 조회
        String getMyAccountsUri = linkTo(methodOn(AccountController.class).getMyAccounts()).toString();
        response.addLink("get-my-accounts", getMyAccountsUri, "GET");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "이체 단건 상세 조회", description = "은행거래고유번호를 사용하여 이체 금액, 상태, 거래 일시 등 상세 내역을 조회합니다. 본인이 발생시킨 거래만 조회할 수 있습니다.")
    @GetMapping("/{bankTranId}")
    public ResponseEntity<TransferResponse> getTransfer(@PathVariable String bankTranId) {
        TransferResponse response = transferService.getTransfer(bankTranId);

        String selfUri = linkTo(methodOn(TransferController.class).getTransfer(bankTranId)).toString();
        response.addLink("self", selfUri, "GET");

        String getMyAccountsUri = linkTo(methodOn(AccountController.class).getMyAccounts()).toString();
        response.addLink("get-my-accounts", getMyAccountsUri, "GET");

        return ResponseEntity.ok(response);
    }
}