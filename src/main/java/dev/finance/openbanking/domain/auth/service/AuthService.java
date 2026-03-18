package dev.finance.openbanking.domain.auth.service;

import dev.finance.openbanking.domain.auth.dto.LoginRequest;
import dev.finance.openbanking.domain.auth.dto.SignupRequest;
import dev.finance.openbanking.domain.auth.dto.TokenResponse;
import dev.finance.openbanking.domain.user.entity.User;
import dev.finance.openbanking.domain.user.repository.UserRepository;
import dev.finance.openbanking.global.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    // 회원가입
    @Transactional
    public void signup(SignupRequest request) {
        if (userRepository.existsByLoginId(request.getLoginId())) {
            throw new IllegalStateException("이미 존재하는 아이디입니다.");
        }

        User user = User.builder()
                .loginId(request.getLoginId())
                // 비밀번호를 BCrypt로 암호화해서 저장
                .password(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .build();

        userRepository.save(user);
    }

    // 로그인 및 토큰 발급
    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        // 아이디 확인
        User user = userRepository.findByLoginId(request.getLoginId())
                .orElseThrow(() -> new IllegalArgumentException("가입되지 않은 아이디입니다."));

        // 비밀번호 확인 (평문과 암호화된 문자열 비교)
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }

        // 인증 성고 -> JWT 토큰 생성
        String token = jwtProvider.createToken(user.getLoginId());
        return new TokenResponse(token);
    }
}