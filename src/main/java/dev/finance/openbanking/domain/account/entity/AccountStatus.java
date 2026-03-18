package dev.finance.openbanking.domain.account.entity;

public enum AccountStatus {
    ACTIVE,     // 정상
    SUSPENDED,  // 거래 정지
    CLOSED      // 해지됨
}