/**
 * 수가변경 검색 파라미터
 */
export interface AmtChangeSearchParam {
  startReqDt: string | null // 의뢰일자 시작
  endReqDt: string | null // 의뢰일자 종료
  startCreateDt: string | null // 등록일자 시작
  endCreateDt: string | null // 등록일자 종료
  startReqNo: number | null // 의뢰번호 시작
  endReqNo: number | null // 의뢰번호 종료
  directAcctCd: string | null // 직접거래처 코드
  directCdNm: string | null // 직접거래처 검색어
  custCd: string | null // 재수탁거래처 코드
  custCdNm: string | null // 재수탁거래처 검색어
  tstCd: string | null // 검사코드
  tstCdNm: string | null // 검사코드/명 검색어
  lastApprStatCd: string | null // 승인상태 (공통코드: LAST)
  creator: string | null // 등록자 ID
  creatorNm: string | null // 등록자명
  creatorIdNm: string | null // 등록자 검색어
  patientNm: string | null // 수진자명
  patientId: string | null // 수진자 ID
  priceChangeCd: string | null // 사유코드 (공통코드: CCRS)
  myApproval: boolean // 내 결재 필터 (내가 등록했거나 내가 승인해야 하는 항목)
  tstLargeCateCd?: string | null
  tstMediumCateCd?: string | null
  deptCd?: string | null
}

/**
 * 수가변경 목록 응답
 */
export interface AmtChangeResponse {
  amtChgId: string // UUID
  tstReqDt: string // 의뢰일자
  tstReqNo: number // 의뢰번호
  tstCd: string // 검사코드
  tstNm: string // 검사명 (조인)
  custCd: string // 고객코드 (조인)
  custNm: string // 고객명 (조인)
  directCustNm: string // 직접거래처 (조인)
  patientNm: string // 수진자 (조인)
  stndPrice: number // 기준수가 (조인: rbs_tst_item.stnd_price)
  demandCharge: number // 청구수가 (조인: rbs_tst_item.demand_charge)
  supval: number // 공급가액 (조인: rbs_tst_item.supval)
  addtax: number // 부가세 (조인: rbs_tst_item.addtax)
  beforeChangePrice: number // 변경전가격
  afterChangePrice: number // 변경수가
  priceChangeCd: string // 변경사유코드
  priceChangeNm: string // 변경사유명 (공통코드 조인)
  remark: string // 메모
  oldTstReqDt: string // 관련의뢰일자
  oldTstReqNo: number // 관련의뢰번호
  apprLvlCd: string // 결재레벨코드 (공통코드: APLV)
  apprLvlNm: string // 결재레벨명
  currApprSeq: number // 현재결재순번
  currApproverNm: string | null // 현재 결재자명
  apprInfoNo: number // 결재정보번호
  apprSubmsDtime: string // 결재상신일시
  lastApprStatCd: string // 마지막결재상태코드 (공통코드: LAST)
  lastApprStatNm: string // 마지막결재상태명
  creator: string // 등록자
  creatorNm: string // 등록자명
  createDtime: string // 등록일시
  // 권한 플래그 (백엔드에서 계산)
  canApproveThisItem: boolean // 현재 사용자가 승인 가능한지
  canDeleteThisItem: boolean // 현재 사용자가 삭제 가능한지
}

/**
 * 수가변경 목록 페이지 응답
 */
export interface AmtChangePageResponse {
  content: AmtChangeResponse[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}
