// 검사결과 - 보고서 DTO 타입 정의

/**
 * 검색 조건 파라미터
 */
export type TestResultSearchParam = {
  reqStartDt: string // 의뢰일 시작 (YYYY-MM-DD)
  reqEndDt: string // 의뢰일 종료 (YYYY-MM-DD)
  reportDt?: string | null // 보고일 (YYYY-MM-DD)
  directAcctCd?: string | null // 거래처 코드
  custCd?: string | null // 병원 코드
  directAcctCdNm?: string | null // 거래처 사용자 입력값(자동완성 미선택시 검색어)
  custCdNm?: string | null // 재수탁거래처 사용자 입력값(자동완성 미선택시 검색어)
  reqNoFrom?: number | null // 의뢰번호 시작
  reqNoTo?: number | null // 의뢰번호 종료
  tstCd?: string | null // 검사코드
  deptCd?: string | null // 부서코드
  deliveryYn?: string | null // 배포여부
  patNm?: string | null // 수진자명
  hospChartNo?: string | null // 차트번호
  wrklstCds?: string[] // 워크코드 목록
  resampleOnly?: boolean // true면 LIMS 리샘플(재채취) 요청이 있는 항목만
}

/**
 * 검사결과 목록 응답 (리스트 테이블 전용 lean 타입)
 */
export type TestResultListResponse = {
  tstReportId: string
  tstReqDt: string
  tstReqNo: number
  patientNm?: string
  hospChartNo?: string | null
  tstCd: string
  tstNm?: string
  directAcctCd?: string
  custCd?: string
  directAcctNm?: string
  custNm?: string
  deliveryYn: boolean
  atchGrupId?: string | null
  genomeRegNo?: string | null
  tstReqStatCd?: string | null
  tstReqStatNm?: string | null
  rerYn?: string | null
  closingCd?: string | null
  tstTatDt?: string | null
  limsTatDt?: string | null
  limsRcvDtime?: string | null
  // --- 리샘플(검체 재채취) ---
  resampleYn: boolean // LIMS 리샘플 요청이 있으면 true (컬럼 'O')
  resampleCd?: string | null // 리샘플 사유코드 (RSMP). 목록에는 표시하지 않음
  resampleReqDtime?: string | null // LIMS 리샘플 요청일시
  resampleOrderedYn: boolean // 재의뢰가 이미 등록됐으면 true → [리샘플 의뢰] 비활성
}

/**
 * 검사결과 상세 응답 (row 클릭 시 detail API 전용)
 */
export type TestResultDetailResponse = {
  tstReportId: string
  tstReqDt: string
  tstReqNo: number
  tstCd: string
  rstShort?: string | null
  rstTxt?: string | null
  rstUrl?: string | null
  atchGrupId?: string | null
  deliveryYn: boolean
  memo?: string | null
}

/**
 * 검사결과 보고서 수정
 */
export type TestReportUpdateRequest = {
  tstReportId: string
  atchGrupId?: string
  rstShort?: string
  rstTxt?: string
  rstUrl?: string
  memo?: string
  deliveryYn?: boolean
}

/**
 * 배포 요청
 */
export type DeliveryRequest = {
  deliveryMethod: string
}

/**
 * 배포 결과
 */
export type DeliveryResult = {
  success: boolean
  deliveryDtime: string
  message?: string | null
}

/**
 * 보고서 탭 타입
 */
export enum ReportTabType {
  REPORT = 0, // 보고서 (PDF 파일)
  SHORT = 1, // 결과(단문)
  LONG = 2, // 결과(장문)
  URL = 3, // 결과(URL)
}

// ============================================
// 자동완성 관련 타입
// ============================================

// 거래처 자동완성
export interface CustomerAutoComplete {
  custCd: string
  custNm: string
}

// 병원 자동완성
export interface HospitalAutoComplete {
  hospCd: string
  hospNm: string
}

// 검사종목 자동완성
export interface TestCodeAutoComplete {
  tstCd: string
  tstNm: string
  tstAbbrNm?: string
}

// 부서 자동완성
export interface DeptAutoComplete {
  deptCd: string
  deptNm: string
}
