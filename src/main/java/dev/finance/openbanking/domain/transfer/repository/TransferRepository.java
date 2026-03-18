package dev.finance.openbanking.domain.transfer.repository;

import dev.finance.openbanking.domain.transfer.entity.Transfer;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
    // 은행거래고유번호로 이체 내역 찾기
    Optional<Transfer> findByBankTranId(String bankTranId);
}
