package dev.finance.openbanking.global.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Component
public class JwtProvider {

    @Value("${jwt.secret}") // application.properties에서 가져올 비밀키
    private String salt;
    private SecretKey secretKey;
    private final long exp = 1000L * 60 * 60; // 토큰 유효시간: 1시간

    @PostConstruct
    protected void init() {
        secretKey = Keys.hmacShaKeyFor(salt.getBytes(StandardCharsets.UTF_8));
    }

    // 토큰 생성
    public String createToken(String loginId) {
        Claims claims = Jwts.claims().subject(loginId).build();
        Date now = new Date();
        return Jwts.builder()
                .claims(claims)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + exp))
                .signWith(secretKey)
                .compact();
    }

    // 토큰에서 아이디 추출
    public String getLoginId(String token) {
        return Jwts.parser().verifyWith(secretKey).build()
                .parseSignedClaims(token).getPayload().getSubject();
    }

    // 토큰 유효성 검증
    public boolean validateToken(String token) {
        try {
            return !Jwts.parser().verifyWith(secretKey).build()
                    .parseSignedClaims(token).getPayload().getExpiration().before(new Date());
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            log.warn("만료된 JWT 토큰입니다.");
        } catch (io.jsonwebtoken.security.SecurityException | io.jsonwebtoken.MalformedJwtException e) {
            log.warn("잘못된 JWT 서명입니다.");
        } catch (Exception e) {
            log.error("JWT 토큰 검증 중 오류 발생", e);
        }
        return false;
    }
}