# LIMS 추가등록정보(참고치) Upsert API 명세서

## 1. 개요

LIMS에서 의뢰 단위의 추가등록정보(rbs_ref_item)를 등록/수정할 수 있는 API.
기존 데이터가 있으면 UPDATE, 없으면 INSERT (부분 upsert).
전송하지 않은 항목은 변경하지 않음.

## 2. 엔드포인트

```
PUT /api/lims/validations/{tstReqDtNo}
```

- 인증: `Authorization: Bearer {API_KEY}`
- Content-Type: `application/json`

## 3. Path Parameter

| 파라미터 | 타입 | 필수 | 설명 |
|---|---|---|---|
| tstReqDtNo | String | Y | 의뢰번호 (yyyyMMdd + 7자리, 총 15자리). 예: `202608061715000` |

## 4. Request Body

```json
{
  "items": [
    { "refCd": "TA0090", "refCont": "221925" },
    { "refCd": "TA0091", "refCont": "홍길동" }
  ]
}
```

| 필드 | 타입 | 필수 | 설명 |
|---|---|---|---|
| items | Array | Y | 추가등록정보 목록 |
| items[].refCd | String | Y | 참조항목코드 (예: TA0028) |
| items[].refCont | String | Y | 참조내용 (최대 500자) |

## 5. Response (200 OK)

```json
{
  "inserted": 1,
  "updated": 2
}
```

| 필드 | 타입 | 설명 |
|---|---|---|
| inserted | Int | 신규 등록 건수 |
| updated | Int | 기존 데이터 변경 건수 |

> 동일 값 전송 시 `inserted=0, updated=0` 반환 (변경 없음)

## 6. Error Response

### 6-1. 마감 건 수정 시도 (422)

```json
{
  "status": 422,
  "error": "BILLING_CLOSED",
  "message": "마감된 검사항목이 있어 수정할 수 없습니다."
}
```

### 6-2. 유효하지 않은 참조항목코드 (422)

```json
{
  "status": 422,
  "error": "INVALID_REF_CONT",
  "message": "Invalid value '...' for ref 'TA0028'"
}
```

### 6-3. 인증 실패 (401)

API Key 누락 또는 유효하지 않은 경우

## 7. 처리 규칙

- UK(`tst_req_dt`, `tst_req_no`, `ref_cd`) 기준으로 존재 여부 판단
- 존재하면: `ref_cont`, `updater`, `update_dtime` UPDATE
- 미존재하면: 신규 INSERT (`ref_item_id` = UUID 자동생성)
- 변경 건에 대해 이력(`rbs_ref_item_hst`) 생성 (`hst_cd` = HST_M)
- 이력의 `lims_apply_cd` = LACD_SEND (LIMS 배치 재전송 대상 제외)
- 마감(`CLCD_Y`)된 의뢰는 수정 거부

## 8. 테스트 예시

### 단건 UPDATE

```http
PUT /api/lims/validations/202608061715000
Authorization: Bearer QkVBQkFBNjUtNjFGRC00RUFDLTgxRTktODA2Qzc5MjAxMjM2
Content-Type: application/json

{ "items": [{ "refCd": "TA0090", "refCont": "999999" }] }
```

```
=> 200 OK  { "inserted": 0, "updated": 1 }
```

### 다건 (UPDATE 2건 + INSERT 1건)

```http
PUT /api/lims/validations/202608061715000
Authorization: Bearer QkVBQkFBNjUtNjFGRC00RUFDLTgxRTktODA2Qzc5MjAxMjM2
Content-Type: application/json

{ "items": [
    { "refCd": "TA0090", "refCont": "221925" },
    { "refCd": "TA0091", "refCont": "홍길동" },
    { "refCd": "TA0093", "refCont": "신규값" }
] }
```

```
=> 200 OK  { "inserted": 1, "updated": 2 }
```
