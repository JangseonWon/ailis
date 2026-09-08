# User 엔티티

## 개요
사용자 마스터 정보를 관리하는 도메인 엔티티입니다.

## 엔티티 속성

| 속성명            | Kotlin 타입 | 설명                                    |
|----------------|-------------|---------------------------------------|
| userId         | String | 사용자아이디 (Primary Key)                  |
| userNm         | String | 사용자명                                  |
| deptCd         | String? | 부서코드 (nullable)                       |
| empNo          | String? | 사번 (nullable)                         |
| langTypeCd     | String? | 사용자의 언어유형 (예: 한국이름의 경우 KR) (nullable) |
| natnCd         | String? | 사용자의 국가 (nullable)                    |
| userEngNm      | String? | 영문이름 (nullable)                       |
| ofpoCd         | String? | 직급코드 (nullable)                       |
| jbpoCd         | String? | 직책코드 (nullable)                       |
| emailAddr      | String? | 이메일주소 (nullable)                      |
| bzMoblPhno     | String? | 업무용휴대폰번호 (nullable)                   |
| moblPhno       | String? | 휴대폰번호 (nullable)                      |
| offcTelNo      | String? | 사무실전화번호 (nullable)                    |
| offcExtnTelNo  | String? | 사무실내선번호 (nullable)                    |
| emplDivCd      | String | 직원구분코드 : 정직원, 계약직, 외부직원               |
| userStat       | String | 사용자 상태 : 임시, 재직, 휴직, 퇴직               |
| pswd           | String? | 사용자의 비밀번호 (nullable)                  |
| pswdChngDt     | LocalDateTime? | 비밀번호 변경한 일시 (nullable)                |
| pswdIntlYn     | Boolean | 비밀번호의 초기화 여부                          |
| loginFailNum   | Int | 로그인실패횟수                               |
| lastLoginDtime | LocalDateTime? | 마지막로그인일시 (nullable)                   |
| ecnyDt         | LocalDate | 입사일자                                  |
| lcnyDt         | LocalDate? | 퇴사일자 (nullable)                       |
| basicRoleCd    | String? | 기본역할코드 (nullable)                     |
| addRoleLst     | String? | 추가역할목록 (nullable)                     |
| remark         | String? | 비고 (nullable)                         |
| loginPossYn    | Boolean | 로그인가능여부                               |
| useYn          | Boolean | 사용여부                                  |
| creator        | String | 생성자                                   |
| createDtime    | LocalDateTime | 생성일시                                  |
| updater        | String | 수정자                                   |
| updateDtime    | LocalDateTime | 수정일시                                  |

## 특이사항
- userId는 사용자를 식별하는 Primary Key입니다.
- deptCd는 Department 엔티티와 외래키 관계입니다.
- emplDivCd는 직원 구분(정직원/계약직/외부직원)을 나타냅니다.
- userStat는 사용자 상태(임시/재직/휴직/퇴직)를 나타냅니다.
- pswdIntlYn은 비밀번호 초기화 여부를 true/false로 관리합니다.
- lcnyDt가 null이면 현재 재직 중인 사용자입니다.
- addRoleLst는 여러 추가 역할을 포함할 수 있는 목록 형태입니다.
- useYn은 true/false 값을 가지는 Boolean 타입입니다.
- 외래키 관계: deptCd → Department.deptCd
- 날짜/시간 필드는 `LocalDateTime` 타입을 사용하며, 타임존 정보는 포함하지 않습니다.