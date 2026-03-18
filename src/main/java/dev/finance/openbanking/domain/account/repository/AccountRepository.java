package dev.finance.openbanking.domain.account.repository;

import dev.finance.openbanking.domain.account.entity.Account;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    // 중복 등록 방지
    boolean existsByAccountNum(String accountNum);

    // 상세 조회
    Optional<Account> findByFintechUseNum(String fintechUseNum);

    // 특정 유저의 모든 계좌 목록 조회
    List<Account> findByUserId(String userId);

    // 은행코드와 계좌번호로 계좌 찾기 (입금 목적지 조회용)
    Optional<Account> findByBankCodeStdAndAccountNum(String bankCodeStd, String accountNum);
}