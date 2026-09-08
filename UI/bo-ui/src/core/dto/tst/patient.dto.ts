type PatientHstSearchParam = {
  startTstReqDt?: string
  endTstReqDt?: string
  startTstReqNo?: number
  endTstReqNo?: number
  startWorkDt?: string
  endWorkDt?: string
}

type PatientDocumentSearchParam = {
  startTstReqDt?: string
  endTstReqDt?: string
  startTstReqNo?: number
  endTstReqNo?: number
  reqRegYn?: boolean
  agmtRegYn?: boolean
  patNm?: string
  tstCd?: string
}

type PatientHstResponse = {
  patientHstId: string // UUID
  tstReqDivCd?: string // 의뢰구분(RQDV)
  tstReqStatCd?: string // 의뢰상태(RQST)
  tstReqDt: string // 접수일자
  tstReqNo: string // 접수번호
  directAcctCd: string // 직접거래처코드
  directAcctNm?: string // 직접거래처명   cust_mst name 치환
  custCd?: string // 고객코드
  custNm?: string // 고객명        cust_mst name 치환
  patNm?: string // 수진자명
  hstMemo?: string // 이력메모
  workDtime: string // 삭제일시
}

type PatientDocumentStatusResponse = {
  tstReqDivCd?: string // 의뢰 구분 코드 (RQDV)
  tstReqStatCd?: string // 의뢰 상태 코드 (RQST_S)
  tstReqDt?: string // 의뢰일자
  tstReqNo?: string // 의뢰번호
  patientId: string // 수진자 고유 id
  patNm?: string // 수진자명
  custCd?: string // 고객코드
  custNm?: string // 고객명
  directAcctCd?: string // 직접거래처 코드
  directAcctNm?: string // 직접거래처 명
  bzoffiCd?: string // 영업소 코드
  bzoffiNm?: string // 영업소명
  atchFileGrupId?: string // 첨부파일그룹아이디
  tstItemId?: string // 검사항목 아이디 (행 단위 키)
  tstCd?: string // 검사코드
  tstNm?: string // 검사명
  genomeRegNo?: string // 타기관등록번호
  files?: PatientDocumentFileDto[]
}

// 의뢰서/동의서 보관 주체가 LIMS(S3)로 넘어가면서 csy_atch_file 기준에서
// tst_scm.rbs_tst_doc 기준으로 바뀌었다. 이미지/다운로드는 tstDocId 로 조회한다.
type PatientDocumentFileDto = {
  tstDocId: string // 제출서류 아이디
  docDivCd: string // 서류구분코드 (TST_REQ_DOC / 10:동의서 20:의뢰서 12:통합문서)
  docSeq: number // 동일 구분 내 연번
  orgFileName?: string // 표시용 원본 파일명
}

export type {
  PatientHstSearchParam,
  PatientHstResponse,
  PatientDocumentSearchParam,
  PatientDocumentStatusResponse,
  PatientDocumentFileDto,
}
