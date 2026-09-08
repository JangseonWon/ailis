# RoleAuthMapping 엔티티

## 개요
역할별 권한코드 맵핑 정보를 관리하는 도메인 엔티티입니다.

## 엔티티 속성

| 속성명           | Kotlin 타입 | 설명 |
|---------------|-------------|------|
| roleAuthMpgId | Long | 권한맵핑아이디 (Primary Key) |
| roleCd        | String | 권한그룹코드 |
| roleDivCd     | String? | 권한그룹구분코드 (nullable) |
| roleTypeCd    | String | 권한그룹유형코드 - 기본역할, 추가역할 |
| authCdLst     | String? | 권한코드목록 (nullable) |
| creator       | String | 생성자 |
| createDtime   | LocalDateTime | 생성일시 |
| updater       | String | 수정자 |
| updateDtime   | LocalDateTime | 수정일시 |

## 특이사항
- roleAuthMpgId는 시퀀스로 자동 생성됩니다.
- roleDivCd와 authCdLst는 선택적 필드입니다.
- roleTypeCd는 기본역할과 추가역할을 구분하는 코드입니다.
- authCdLst는 여러 권한코드를 포함할 수 있는 목록 형태입니다.
- 날짜/시간 필드는 `LocalDateTime` 타입을 사용하며, 타임존 정보는 포함하지 않습니다.