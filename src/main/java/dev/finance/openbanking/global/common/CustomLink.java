package dev.finance.openbanking.global.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CustomLink {
    private String rel;     // 링크의 목적 (예: self, transfer, cancel)
    private String href;    // 호출할 URI (예: /api/transfers)
    private String method;  // HTTP 메서드 (GET, POST, PUT, DELETE)
}