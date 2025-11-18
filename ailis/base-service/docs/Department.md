# Department 엔티티

## 개요
부서 마스터 정보를 관리하는 도메인 엔티티입니다. 계층적 부서 구조를 지원합니다.

## 엔티티 속성

| 속성명           | Kotlin 타입 | 설명 |
|---------------|-------------|------|
| deptCd        | String | 부서코드 (Primary Key) |
| upDeptCd      | String | 현재 부서의 상위부서 연결을 위한 코드 |
| deptNm        | String | 부서명 |
| deptAbbrNm    | String? | 부서약어명 (nullable) |
| deptEngNm     | String? | 부서 영문명 (nullable) |
| deptEngAbbrNm | String? | 부서영문 약어명 (nullable) |
| deptLvl       | Int | 부서를 Tree로 표기하기 위한 부서 레벨 |
| sortOrder     | Int | 정렬순서 |
| deptheadId    | String? | 부서장의 사용자아이디 (nullable) |
| deptTypeCd    | String | 부서유형코드 - 검사/영업/외부 |
| locDivCd      | String? | 지역구분코드 (nullable) |
| deptOpenDt    | LocalDate | 부서개설일자 |
| deptCloseDt   | LocalDate? | 부서폐쇄일자 (nullable) |
| telNo         | String? | 전화번호 (nullable) |
| faxNo         | String? | 팩스번호 (nullable) |
| zipcd         | String? | 우편번호 (nullable) |
| addr1         | String? | 주소1 (nullable) |
| addr2         | String? | 주소2 (nullable) |
| useYn         | Boolean | 사용여부 |
| creator       | String | 생성자 |
| createDtime   | LocalDateTime | 생성일시 |
| updater       | String | 수정자 |
| updateDtime   | LocalDateTime | 수정일시 |

## 특이사항
- deptCd는 부서를 식별하는 Primary Key입니다.
- upDeptCd를 통해 상위 부서와의 계층 관계를 표현합니다.
- deptLvl은 부서의 깊이를 나타내는 레벨 정보입니다.
- deptCloseDt가 null이면 현재 운영 중인 부서입니다.
- useYn은 true/false 값을 가지는 Boolean 타입입니다.
- 외래키 관계: upDeptCd → deptCd (자기 참조)
- 날짜/시간 필드는 `LocalDateTime` 타입을 사용하며, 타임존 정보는 포함하지 않습니다.