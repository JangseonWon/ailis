/**
 * 검사의뢰 제출서류(의뢰서/동의서) 타입.
 *
 * 파일 실물은 LIMS 가 관리하는 S3 에만 있고, ARIS 는 "의뢰 <-> S3 객체" 매핑만 보관한다.
 * 화면에서는 파일을 추가/삭제하지 않는다(조회 전용).
 */

/** 서류구분코드. 시스템코드 그룹 TST_REQ_DOC 과 동일하다. */
const TST_DOC_DIV = {
  /** 동의서 */
  AGREEMENT: 'TST_REQ_DOC_10',
  /** 의뢰서 + 동의서 합본 */
  COMBINED: 'TST_REQ_DOC_12',
  /** 의뢰서 */
  REQUEST: 'TST_REQ_DOC_20',
} as const

/**
 * "의뢰서" 로 카운트되는 코드 목록.
 *
 * 통합문서는 의뢰서와 동의서 양쪽에 모두 포함된다.
 * 이 규칙을 화면마다 코드로 나열하면 반드시 한 곳에서 빠지므로 여기 한 곳에 모은다.
 */
const REQUEST_FORM_CODES: string[] = [TST_DOC_DIV.REQUEST, TST_DOC_DIV.COMBINED]

/** "동의서" 로 카운트되는 코드 목록. 통합문서 포함. */
const CONSENT_FORM_CODES: string[] = [TST_DOC_DIV.AGREEMENT, TST_DOC_DIV.COMBINED]

type TstDocSearchParam = {
  tstReqDt: string
  tstReqNo: number
  tstCd?: string
}

type TstDocResponse = {
  tstDocId: string // 제출서류 아이디
  docDivCd: string // 서류구분코드 (TST_REQ_DOC)
  docDivNm?: string // 서류구분명
  tstCd?: string // 검사코드 (없으면 의뢰 단위 서류)
  docSeq: number // 동일 구분 내 연번
  orgFileName?: string // 표시용 원본 파일명
  fileExt?: string // 확장자
  fileSize?: number // 파일 크기(byte)
  mapUser?: string // LIMS 매핑 수행자
  mapDtime?: string // LIMS 매핑 일시
  createDtime: string // ARIS 등록일시
}

type TstDocListResponse = {
  tstReqDt: string
  tstReqNo: number
  documents: TstDocResponse[]
}

/** 뷰어가 문서를 여는 데 필요한 최소 정보 */
type TstDocViewerTarget = {
  tstDocId: string
  docDivCd: string
  docSeq: number
  orgFileName?: string
}

export type {
  TstDocSearchParam,
  TstDocResponse,
  TstDocListResponse,
  TstDocViewerTarget,
}

export { TST_DOC_DIV, REQUEST_FORM_CODES, CONSENT_FORM_CODES }
