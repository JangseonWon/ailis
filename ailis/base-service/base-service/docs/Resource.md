# Resource 엔티티

## 개요
시스템 리소스(API 엔드포인트, 메뉴 등)에 대한 정보를 관리하는 도메인 엔티티입니다.

## 엔티티 속성

| 속성명            | Kotlin 타입     | 설명                   |
|----------------|---------------|----------------------|
| resourceId     | Long          | 리소스아이디 (Primary Key) |
| resourceNm     | String        | 리소스명                 |
| resourceTypeCd | String        | 리소스유형코드              |
| path           | String        | 경로                   |
| depth          | Int           | 경로 깊이                |
| selector       | String?       | 선택자 (nullable)       |
| method         | String?       | 메소드 (nullable)       |
| authCd         | String        | 권한코드                 |
| useYn          | Boolean       | 사용여부                 |
| creator        | String        | 생성자                  |
| createDtime    | LocalDateTime | 생성일시                 |
| updater        | String        | 수정자                  |
| updateDtime    | LocalDateTime | 수정일시                 |

## 특이사항
- resourceId는 시퀀스로 자동 생성됩니다.
- selector와 method는 선택적 필드입니다.
- useYn은 true/false 값을 가지는 Boolean 타입입니다.
- 날짜/시간 필드는 `LocalDateTime` 타입을 사용하며, 타임존 정보는 포함하지 않습니다.
