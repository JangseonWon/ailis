type TestRequestResponse = {
  tstReqDt: string
  tstReqNo: string
  patNm?: string
  hospChartNo?: string
  patRrn1?: string
  patBday?: string
  patAge?: string
  patGenderCd?: string
  mediSbjtNm?: string
  sikRoom?: string
  drNm?: string
  spcmTakeDt?: string
  spcmCnt?: string
  memo?: string
  tstReqDivCd: string
  telNo?: string
  custCd?: string
  custNm?: string
  directAcctCd: string
  branchCd?: string
  bzoffiCd?: string
  custMstId?: string
  tstReqStatCd: string
  reportLanCd: string
  atchFileGrupId?: string | null
  salesPics?: SalesPics[]
  tstItems?: TstItems[]
  refItems?: RefItems[]
}

// Command DTO for saving/updating test requests
type TestRequestSaveCommand = {
  tstReqDt: string
  tstReqNo: string
  patNm?: string
  hospChartNo?: string | null
  patRrn1?: string | null
  patBday?: string | null
  patAge?: string | null
  patGenderCd?: string | null
  mediSbjtNm?: string | null
  sikRoom?: string | null
  drNm?: string | null
  spcmTakeDt?: string
  spcmCnt?: string | null
  spcmStatCd?: string | null
  memo?: string | null
  tstReqDivCd: string
  tstReqPathCd?: string // 의뢰경로 (의뢰에 코드 넣을 때는 고객의 연동정보가 아닌 화면 베이스로)
  telNo?: string | null
  custCd?: string
  custNm?: string
  directAcctCd: string
  branchCd?: string
  bzoffiCd?: string
  custMstId?: string
  tstReqStatCd: string
  hstCd: string // Required for save - history code
  hstMemo?: string // Optional for save - history memo
  reportLanCd: string
  atchFileGrupId?: string | null
  salesPics?: SalesPics[]
  tstItems?: TstItems[]
  refItems?: RefItems[]
}

type SalesPics = {
  empUserId: string
  salsTeamCd: string
  empUserNm: string
}

type TstItems = {
  tstCd: string
  tstNm: string
  spcmCd?: string
}

type TstSimpleItems = {
  tstCd: string
  tstNm: string
}

type RefItems = {
  refCd: string
  refNm?: string
  refCont: string
}

type TestRequestPatientResponse = {
  patientId: string
  tstReqDt: string
  tstReqNo: string
  patBday: string
  patNm: string
  hospChartNo: string
  tstReqStatCd: string
  tstReqStatNm: string // 의뢰상태명
  directAcctCd: string // 직접거래처 코드
  directAcctNm: string // 직접거래처명
  custCd: string // 재수탁거래처 코드
  custNm: string // 재수탁거래처명
  createDtime: string
}

type TestRequestPatientSearchParam = {
  // 기존 파라미터 (nullable 통일)
  startTstReqDt: string | null
  endTstReqDt: string | null
  startTstReqNo: number | null
  endTstReqNo: number | null
  deptCd: string | null
  custCdNm: string | null
  custCd: string | null
  custCds: string[]
  patNm: string | null

  // 신규 파라미터 (백엔드 미지원, 추후 추가 예정)
  directAcctCd: string | null // 직접거래처 코드 (자동완성 선택시)
  directAcctNm: string | null // 직접거래처명 (자동완성 선택시)
  directAcctCdNm: string | null // 직접거래처 통합 검색 (직접 입력시)
  hospChartNo: string | null // 차트번호 (직접 입력)
  creator: string | null // 등록자 ID (자동완성 선택시)
  creatorNm: string | null // 등록자명 (자동완성 선택시)
  creatorIdNm: string | null // 등록자 통합 검색 (직접 입력시)
  empUserId: string | null // 영업담당자 ID (자동완성 선택시)
  empUserNm: string | null // 영업담당자명 (자동완성 선택시)
  empUserIdNm: string | null // 영업담당자 통합 검색 (직접 입력시)
  salsTeamCd: string | null // 영업팀 코드 (직접 입력)
  useYn: boolean | null // 사용여부
}

// 검사항목
type TstItemResponse = {
  tstCd: string // 검사코드
  tstNm: string // 검사명
  spcmCd: string | null // 검체코드
  spcmNm: string | null // 검체명
  creator: string // 등록자
  createDtime: string // 등록일시 (ISO string)
}

type TestItemRefItemsResponse = {
  tstCd: string
  refItems: RefItem[]
}

// 참조항목
type RefItemResponse = {
  refCd: string // 참조코드
  refNm: string // 참조명
  refCont: string // 참조내용
}

// 참조항목 저장
type RefItemSaveCommand = {
  refItems: RefItem[]
  hstCd: string
  hstMemo: string
}

type RefItem = {
  refCd: string
  refCont: string
}

// 수진자 상세 (백엔드 PatientDetailResponse와 일치)
type PatientDetailResponse = {
  patientId: string
  tstReqDt: string
  tstReqNo: number
  tstReqPathCd: string | null
  tstReqDivCd: string | null
  tstReqStatCd: string | null
  patNm: string | null
  patRrn1: string | null
  patGenderCd: string | null
  patBday: string | null
  patAge: number | null
  patEmail: string | null
  directAcctCd: string
  directAcctBar: string | null
  custCd: string
  hospChartNo: string | null
  memo: string | null
  reportLanCd: string
  remark: string | null
  reqRegYn: boolean
  agmtRegYn: boolean
  mediSbjtNm: string | null
  drNm: string | null
  sikRoom: string | null
  spcmTakeDt: string | null
  spcmCnt: number | null
  atchFileGrupId: string | null
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

type SampleDetail = {
  spcmId: string
  tstCd: string
  spcmCd: string
  spcmNm: string
  sortOrder: number
  estlYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

type AdditionalInfo = {
  refItemId: string
  tstCd: string
  refCd: string
  refCateCd: string
  sortOrder: number
  refNm: string
  estlYn: boolean
  value?: any
  type?: string
  refType?: string
  dataFormat?: string
  refMinVal?: number
  refMaxVal?: number
}

type TstRequestSearchParam = {
  tstReqDt: string
  tstReqNo: number
}

// 시검신청 의뢰목록 검색 파라미터
type TstItemListSearchParam = {
  startTstReqDt: string | null
  endTstReqDt: string | null
  startTstReqNo: number | null
  endTstReqNo: number | null
  deptCd: string | null
  deptCds: string[]
  custCdNm: string | null
  custCd: string | null
  custCds: string[]
  patNm: string | null
  hospChartNo: string | null
  directAcctCd: string | null
  directAcctNm: string | null
  directAcctCdNm: string | null
  creator: string | null
  creatorNm: string | null
  creatorIdNm: string | null
  empUserId: string | null
  empUserNm: string | null
  empUserIdNm: string | null
  salsTeamCd: string | null
  reqDivCd: string | null
  tstDeptCd: string | null
  wrklstCds: string[]
  tstCd: string | null
  tstCds?: string[]
  genomeRegNo: string | null
}

// 시검신청 의뢰목록 응답 (TstItemListInfo 기반)
type TstItemListResponse = {
  tstItemId: string
  reqDivCd: string | null // 구분
  reqStatCd: string | null // 의뢰단계 코드
  reqStatNm: string | null // 상태명
  tstReqDt: string // 등록일자
  tstReqNo: number // 등록번호
  genomeRegNo: string | null // 타기관등록번호
  custCd: string // 재수탁거래처코드
  custNm: string | null // 재수탁거래처명
  directAcctCd: string // 거래처코드
  directAcctNm: string | null // 거래처명
  patNm: string // 수진자명
  patAge: number | null // 나이
  patGenderCd: string | null // 성별
  patBday: string | null // 생년월일
  hospChartNo: string | null // 차트번호
  spcmCd: string | null // 검체코드
  spcmNm: string | null // 검체명
  tstCd: string // 검사코드
  tstNm: string // 검사항목명
  mediSbjtNm: string | null // 진료과명
  memo: string | null // 기타메모
  stndPrice: number // 기준수가
  demandCharge: number // 청구수가
  supval: number // 공급가액
  addtax: number // 부가세
  insuCd: string | null // 보험코드
  creator: string | null // 등록자
  createDtime: string | null // 오더등록일시
  tstTatDt: string | null // 결과보고예정일
  agmtRegYn: boolean // 동의서
  reqRegYn: boolean // 의뢰서
  limsRcvDtime: string | null // 검사종료일
  limsTatDt: string | null // 지놈예정일
  awbNo: string | null // 운송번호
  awbComNm: string | null // 운송사명
}

type DeptByUser = {
  deptCd: string
  deptNm: string
  userId: string
  userNm: string
}

// 리샘플 재의뢰 생성 (BO [리샘플 의뢰] 팝업 → req-service POST /api/req/rbs/requests/resample)
// 원 의뢰의 변하지 않는 정보는 서버가 복사하므로 채취 정보와 참조항목만 보낸다.
// TA0093 은 서버가 강제 주입한다 (보내도 무시됨).
type ResampleOrderCommand = {
  srcTstReqDt: string // 원 의뢰일자 (YYYY-MM-DD)
  srcTstReqNo: number // 원 의뢰번호
  tstCd: string // 리샘플 대상 검사코드
  spcmTakeDt: string // 채취일 (필수)
  spcmCnt: number // 검체수 (필수, 1 이상)
  mediSbjtNm?: string | null
  drNm?: string | null
  memo?: string | null
  refItems?: { refCd: string; refCont: string }[]
}

type ResampleOrderResponse = {
  patientId: string
  tstReqDt: string
  tstReqNo: number
}

export type {
  ResampleOrderCommand,
  ResampleOrderResponse,
  TestRequestPatientResponse,
  TestRequestPatientSearchParam,
  TstItemResponse,
  RefItemResponse,
  PatientDetailResponse,
  TestRequestResponse,
  TestRequestSaveCommand,
  TstSimpleItems,
  SampleDetail,
  AdditionalInfo,
  TstRequestSearchParam,
  TstItems,
  TestItemRefItemsResponse,
  RefItemSaveCommand,
  RefItem,
  DeptByUser,
  TstItemListSearchParam,
  TstItemListResponse,
}
