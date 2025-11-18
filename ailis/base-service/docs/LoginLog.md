# LoginLog 엔티티

## 개요
사용자의 로그인 로그 이력을 관리하는 도메인 엔티티입니다.

## 엔티티 속성

| 속성명          | Kotlin 타입 | 설명 |
|--------------|-------------|------|
| loginLogId   | Long | 로그인로그아이디 (Primary Key) |
| userId       | String | 사용자아이디 |
| deptNm       | String? | 로그인한 사용자의 부서명 (nullable) |
| userNm       | String? | 로그인한 사용자명 (nullable) |
| accessIpAddr | String? | 접속자의 IP주소 (nullable) |
| macAddr      | String? | 접속자의 MAC 주소 (nullable) |
| loginDtime   | LocalDateTime? | 로그인일시 (nullable) |
| logoutDtime  | LocalDateTime? | 로그아웃일시 (nullable) |
| creator      | String | 생성자 |
| createDtime  | LocalDateTime | 생성일시 |
| updater      | String | 수정자 |
| updateDtime  | LocalDateTime | 수정일시 |

## 특이사항
- loginLogId는 시퀀스로 자동 생성됩니다.
- userId는 User 엔티티와 연관관계가 있습니다.
- deptNm과 userNm은 로그인 시점의 정보를 스냅샷으로 저장합니다.
- logoutDtime이 null이면 아직 로그아웃하지 않은 세션입니다.
- accessIpAddr과 macAddr을 통해 접속 위치를 추적할 수 있습니다.
- 날짜/시간 필드는 `LocalDateTime` 타입을 사용하며, 타임존 정보는 포함하지 않습니다.
- 감사 목적으로 사용되는 로그 테이블입니다.