package dev.finance.openbanking.global.common;

import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
public abstract class BaseResponse {

    // JSON 응답 시 'links'라는 이름의 배열로 직렬화
    private final List<CustomLink> links = new ArrayList<>();

    // 링크를 쉽게 추가하기 위한 편의 메서드
    public void addLink(String rel, String href, String method) {
        this.links.add(new CustomLink(rel, href, method));
    }
}