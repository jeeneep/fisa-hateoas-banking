package dev.finance.openbanking.domain.transfer.service;

import dev.finance.openbanking.domain.account.entity.Account;
import dev.finance.openbanking.domain.account.repository.AccountRepository;
import dev.finance.openbanking.domain.transfer.dto.TransferRequest;
import dev.finance.openbanking.domain.transfer.dto.TransferResponse;
import dev.finance.openbanking.domain.transfer.entity.Transfer;
import dev.finance.openbanking.domain.transfer.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final TransferRepository transferRepository;
    private final AccountRepository accountRepository;

    @Transactional
    public TransferResponse executeTransfer(TransferRequest request) {
        // 출금 계좌 조회
        Account fromAccount = accountRepository.findByFintechUseNum(request.getFromFintechUseNum())
                .orElseThrow(() -> new IllegalArgumentException("출금 계좌를 찾을 수 없습니다."));

        // 권한 검증: 로그인한 유저 본인의 계좌인지 확인
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!fromAccount.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("본인 소유의 계좌에서만 출금할 수 있습니다.");
        }

        // 입금 계좌 조회 및 검증
        Account toAccount = accountRepository.findByBankCodeStdAndAccountNum(
                        request.getToBankCode(), request.getToAccountNum())
                .orElseThrow(() -> new IllegalArgumentException("입금할 수신 계좌를 찾을 수 없습니다."));

        // 자기 자신에게 이체하는 방어 로직
        if (fromAccount.getId().equals(toAccount.getId())) {
            throw new IllegalArgumentException("출금 계좌와 입금 계좌가 동일할 수 없습니다.");
        }

        // 비즈니스 로직 수행 (트랜잭션으로 묶임 - 출금과 입금이 동시에 성공하거나 동시에 실패함)
        fromAccount.withdraw(request.getTranAmt()); // 내 계좌에서 돈 빼기
        toAccount.deposit(request.getTranAmt());    // 상대 계좌에 돈 넣기

        // 이체 내역 저장
        Transfer transfer = Transfer.builder()
                .bankTranId(request.getBankTranId())
                .fromFintechUseNum(request.getFromFintechUseNum())
                .toBankCode(request.getToBankCode())
                .toAccountNum(request.getToAccountNum())
                .amount(request.getTranAmt())
                .tranDtime(LocalDateTime.now())
                .build();

        transferRepository.save(transfer);

        return TransferResponse.builder()
                .bankTranId(transfer.getBankTranId())
                .tranAmt(transfer.getAmount())
                .tranStatus(transfer.getStatus())
                .tranDtime(transfer.getTranDtime())
                .build();
    }

    // 이체 단건 상세 조회
    @Transactional(readOnly = true)
    public TransferResponse getTransfer(String bankTranId) {
        // 이체 내역 조회
        Transfer transfer = transferRepository.findByBankTranId(bankTranId)
                .orElseThrow(() -> new IllegalArgumentException("이체 내역을 찾을 수 없습니다."));

        // 권한 검증: 이 이체를 발생시킨 출금 계좌의 주인이 현재 로그인한 유저인지 확인
        Account fromAccount = accountRepository.findByFintechUseNum(transfer.getFromFintechUseNum())
                .orElseThrow(() -> new IllegalArgumentException("출금 계좌 정보를 찾을 수 없습니다."));

        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!fromAccount.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("본인의 이체 내역만 조회할 수 있습니다."); // 403 에러
        }

        // 응답 DTO 반환
        return TransferResponse.builder()
                .bankTranId(transfer.getBankTranId())
                .tranAmt(transfer.getAmount())
                .tranStatus(transfer.getStatus())
                .tranDtime(transfer.getTranDtime())
                .build();
    }
}