# 🏦 fisa-hateoas-banking (오픈뱅킹 코어 API 시스템)

> 금융결제원 오픈뱅킹 API 규격을 모티브로 구현한 안전하고 확장 가능한 계좌/이체 코어 시스템입니다.<br>
> HATEOAS를 적용한 REST API Level 3 아키텍처와 Spring Security + JWT 기반의 철저한 인증/인가 처리, <br>
> 그리고 완벽한 트랜잭션 관리를 통해 금융 도메인에 적합한 견고한 백엔드 시스템을 설계했습니다.



## 💡 Key Features & Selling Points

### 1. 금융결제원 오픈뱅킹 데이터 규격 준수
* 실제 금융망에서 사용하는 식별자 체계를 도입하여 실무 환경과 유사하게 모델링했습니다.
* `fintech_use_num` (핀테크이용번호): 계좌번호 노출을 방지하기 위한 24자리 난수 활용
* `bank_tran_id` (은행거래고유번호): 이체 거래의 고유 식별 및 추적 키
* `bank_code_std` (표준은행코드): 금융기관 식별 코드 적용 (예: 088 신한, 004 국민)

### 2. REST API 성숙도 모델 Level 3 (HATEOAS)의 구현
* 클라이언트가 응답 데이터뿐만 아니라 **다음에 수행 가능한 액션(상태 전이)**을 `links` 배열로 전달받도록 설계했습니다.
* 하드코딩된 URI가 아닌 Spring HATEOAS의 `WebMvcLinkBuilder`를 활용하여 동적 링크를 생성합니다.
    * *Ex: 회원가입 성공 -> `login`(로그인) 링크 제공*
    * *Ex: 로그인 성공 -> `create-account`(계좌 개설), `get-my-accounts`(내 계좌 목록) 링크 제공*
    * *Ex: 이체 완료 -> `self`(이체 내역 조회), `check-balance`(출금 계좌 잔액 확인) 링크 제공*

### 3. 무관용(Zero-Trust) 기반의 보안 설계
* **Secure by Default:** 화이트리스트 방식(`permitAll()`)으로 가입/로그인 등 최소한의 엔드포인트만 개방하고, 기본적으로 모든 API 호출을 차단합니다.
* **리소스 소유권 검증 (403 Forbidden):** 유효한 JWT 토큰이더라도, **현재 로그인한 유저와 계좌/이체 내역의 실제 소유주가 다를 경우 즉각 접근을 차단**합니다.
* **비밀번호 단방향 해시:** `BCrypt` 알고리즘을 활용하여 DB 탈취 시에도 사용자 비밀번호를 안전하게 보호합니다.

### 4. 트랜잭션 정합성(ACID) 보장 및 전역 예외 처리
* **수신 계좌 검증 및 원자성 보장:** 계좌 이체 시 단순 출금뿐만 아니라, **입금될 수신 계좌의 존재 여부를 검증하고 출금/입금을 하나의 `@Transactional`로 묶어** 돈이 공중분해 되는 치명적인 버그를 원천 차단했습니다.
* **Soft Delete:** 금융 원장 데이터 보존의 원칙을 지키기 위해, 계좌 해지 시 DB 물리적 삭제 대신 `AccountStatus.CLOSED` 상태값만 변경합니다.
* **Global Exception Handler:** 스프링 내부 에러 추적 로그를 노출하지 않고, 정확한 HTTP 상태 코드(400, 401, 403, 404)와 일관된 포맷의 JSON 에러 메시지를 반환합니다.

### 5. 실무 친화적인 Swagger API 명세서 작성
* `@Tag`, `@Operation`, `@Schema` 어노테이션을 적극 활용하여 API의 목적, 각 필드의 용도 및 제약 조건(예: 은행 코드 목록)을 상세히 기술했습니다.
* `example` 속성을 통해 더미 데이터를 미리 세팅하여 프론트엔드 개발자의 테스트 편의성을 극대화했습니다.

---

## 🏗 API Endpoints

| Domain | Method | URI | Description | Auth |
| :--- | :--- | :--- | :--- | :---: |
| **Auth** | `POST` | `/api/auth/signup` | 신규 회원가입 | ❌ |
| **Auth** | `POST` | `/api/auth/login` | 로그인 및 JWT 토큰 발급 | ❌ |
| **Account** | `POST` | `/api/accounts` | 신규 계좌 개설 (핀테크번호 발급) | ⭕️ |
| **Account** | `GET` | `/api/accounts/me` | 내 명의로 개설된 전체 활성/비활성 계좌 목록 조회 | ⭕️ |
| **Account** | `GET` | `/api/accounts/{fintechNum}` | 특정 계좌 상세 조회 | ❌ |
| **Account** | `POST` | `/api/accounts/{fintechNum}/deposit`| 계좌 입금 (시드머니 충전) | ⭕️ |
| **Account** | `DELETE` | `/api/accounts/{fintechNum}` | 계좌 해지 (잔액 0원 조건) | ⭕️ |
| **Transfer**| `POST` | `/api/transfers` | 타 계좌로 이체 실행 (트랜잭션 보장) | ⭕️ |
| **Transfer**| `GET` | `/api/transfers/{bankTranId}` | 이체 단건 상세 내역 조회 | ⭕️ |

---

## 🛠 Tech Stack
* **Language & Framework:** Java 17, Spring Boot 4.x
* **Database & ORM:** MySQL, Spring Data JPA
* **Security:** Spring Security, JWT (JSON Web Token), BCryptPasswordEncoder
* **Documentation:** Swagger (SpringDoc OpenAPI v2)
* **Architecture:** RESTful API (Level 3 - HATEOAS)
