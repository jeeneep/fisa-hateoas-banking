package dev.finance.openbanking.domain.transfer.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String bankTranId; // 은행거래고유번호

    @Column(nullable = false)
    private String fromFintechUseNum; // 출금 계좌 (우리 시스템 내)

    @Column(nullable = false)
    private String toBankCode; // 입금 은행 코드

    @Column(nullable = false)
    private String toAccountNum; // 입금 계좌 번호

    @Column(nullable = false)
    private Long amount; // 이체 금액

    @Column(nullable = false)
    private LocalDateTime tranDtime; // 거래 일시

    @Builder.Default
    private String status = "COMPLETED"; // 이체 상태
}