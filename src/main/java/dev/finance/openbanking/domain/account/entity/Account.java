package dev.finance.openbanking.domain.account.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "accounts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String userId; // 이 계좌를 생성한 유저의 로그인 ID

    @Column(nullable = false, unique = true, length = 24)
    private String fintechUseNum; // 핀테크이용번호 (24자리 난수)

    @Column(nullable = false, length = 3)
    private String bankCodeStd; // 표준 은행 코드

    @Column(nullable = false, length = 20)
    private String accountNum; // 계좌 번호

    @Column(nullable = false, length = 50)
    private String accountHolderName; // 예금주명

    @Column(nullable = false)
    @Builder.Default
    private Long balance = 0L; // 잔액

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AccountStatus status = AccountStatus.ACTIVE; // 계좌 상태

    // 계좌 해지
    public void closeAccount() {
        this.status = AccountStatus.CLOSED;
    }

    // 입금
    public void deposit(Long amount) {
        this.balance += amount;
    }

    // 출금
    public void withdraw(Long amount) {
        if (this.balance < amount) {
            throw new IllegalStateException("잔액이 부족하여 출금할 수 없습니다.");
        }
        this.balance -= amount;
    }
}