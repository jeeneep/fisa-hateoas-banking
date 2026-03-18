package dev.finance.openbanking.domain.account.service;

import dev.finance.openbanking.domain.account.dto.AccountCreateRequest;
import dev.finance.openbanking.domain.account.dto.AccountResponse;
import dev.finance.openbanking.domain.account.entity.Account;
import dev.finance.openbanking.domain.account.entity.AccountStatus;
import dev.finance.openbanking.domain.account.repository.AccountRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Random;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    @Transactional
    public AccountResponse createAccount(AccountCreateRequest request) {

        // 중복 계좌 검증 (400 Bad Request 유도를 위해 IllegalStateException으로 변경)
        if (accountRepository.existsByAccountNum(request.getAccountNum())) {
            throw new IllegalStateException("이미 등록된 계좌입니다.");
        }

        // 핀테크이용번호 생성 (실무의 금융결제원 망을 모방하여 24자리 난수 생성)
        String fintechUseNum = generateFintechUseNum();

        // 토큰에서 사용자 ID 꺼내기
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();

        // Entity 객체 생성 및 DB 저장
        Account account = Account.builder()
                .userId(currentUserId)
                .fintechUseNum(fintechUseNum)
                .bankCodeStd(request.getBankCodeStd())
                .accountNum(request.getAccountNum())
                .accountHolderName(request.getAccountHolderName())
                .build();

        Account savedAccount = accountRepository.save(account);

        // Response DTO 변환
        return AccountResponse.builder()
                .fintechUseNum(savedAccount.getFintechUseNum())
                .bankName(resolveBankName(savedAccount.getBankCodeStd()))
                .accountNumMasked(maskAccountNum(savedAccount.getAccountNum()))
                .balance(savedAccount.getBalance())
                .status(savedAccount.getStatus().name())
                .build();
    }

    // 계좌 상세 조회
    @Transactional(readOnly = true)
    public AccountResponse getAccount(String fintechUseNum) {
        Account account = accountRepository.findByFintechUseNum(fintechUseNum)
                .orElseThrow(() -> new IllegalArgumentException("계좌를 찾을 수 없습니다."));

        return AccountResponse.builder()
                .fintechUseNum(account.getFintechUseNum())
                .bankName(resolveBankName(account.getBankCodeStd()))
                .accountNumMasked(maskAccountNum(account.getAccountNum()))
                .balance(account.getBalance())
                .status(account.getStatus().name())
                .build();
    }

    // 내 계좌 목록 조회
    @Transactional(readOnly = true)
    public List<AccountResponse> getMyAccounts() {
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();

        List<Account> myAccounts = accountRepository.findByUserId(currentUserId);

        return myAccounts.stream()
                .map(account -> AccountResponse.builder()
                        .fintechUseNum(account.getFintechUseNum())
                        .bankName(resolveBankName(account.getBankCodeStd()))
                        .accountNumMasked(maskAccountNum(account.getAccountNum()))
                        .balance(account.getBalance())
                        .status(account.getStatus().name())
                        .build())
                .toList(); // Java 16 이상
    }

    // 계좌 해지 (Soft Delete)
    @Transactional
    public void deleteAccount(String fintechUseNum) {
        Account account = accountRepository.findByFintechUseNum(fintechUseNum)
                .orElseThrow(() -> new IllegalArgumentException("계좌를 찾을 수 없습니다."));

        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!account.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("타인의 계좌는 해지할 수 없습니다."); // 403 Forbidden 반환
        }

        // 비즈니스 룰: 해지된 계좌인지 확인
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new IllegalStateException("이미 해지된 계좌입니다.");
        }

        // 비즈니스 룰: 잔액이 0원일 때만 해지 가능
        if (account.getBalance() > 0) {
            throw new IllegalStateException("잔액이 0원인 계좌만 해지할 수 있습니다.");
        }

        // 실제 DB 삭제가 아닌 상태값 변경 (Dirty Checking으로 자동 UPDATE 쿼리 발생)
        account.closeAccount();
    }

    @Transactional
    public void deposit(String fintechUseNum, Long amount) {
        Account account = accountRepository.findByFintechUseNum(fintechUseNum)
                .orElseThrow(() -> new IllegalArgumentException("계좌를 찾을 수 없습니다."));
        account.deposit(amount);
    }

    // --- 헬퍼 메서드들---

    // 24자리 난수 생성기
    private String generateFintechUseNum() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 24; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    // 계좌번호 마스킹 (예: 110123456789 -> 110123******)
    private String maskAccountNum(String accountNum) {
        if (accountNum.length() <= 6) return accountNum;
        return accountNum.substring(0, 6) + "*".repeat(accountNum.length() - 6);
    }

    // 은행코드 -> 은행 이름 변환
    private String resolveBankName(String bankCode) {
        return switch (bankCode) {
            case "088" -> "신한은행";
            case "004" -> "KB국민은행";
            case "020" -> "우리은행";
            case "081" -> "하나은행";
            default -> "기타은행";
        };
    }

}