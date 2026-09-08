/**
 * 엑셀 의뢰 Payload - 백엔드 JSON 구조
 */
export interface TstRequestPayload {
  custCd?: string
  patNm?: string
  hospChartNo?: string
  patGenderCd?: string
  patRrn1?: string
  patRrn2?: string
  patAge?: number
  patBday?: string
  patEmail?: string
  directAcctBar?: string
  mediSbjtNm?: string
  drNm?: string
  sikRoom?: string
  memo?: string
  tstReqDt?: string // "2026-01-13" 형식
  spcmTakeDt?: string | null
  refItems: RefItemPayload[]
  tstItems: TstItemPayload[]
}

/**
 * 참조 항목 Payload
 */
export interface RefItemPayload {
  refCd: string
  refCont: string
}

/**
 * 검사 항목 Payload
 */
export interface TstItemPayload {
  tstCd: string
  spcmCd?: string | null // 대표검체 (nullable)
}


/**
 * 엑셀 행 수정 Command (PATCH)
 */
export interface ExcelReqInfoUpdateCommand {
  excelInfoId: string
  tstReqDt: string // "2026-01-13" 형식
  rowNo: number
  procStatCd: string
  errMsg?: string | null
  tstReqNo?: string | null
  payload: string // JSON string
}

/**
 * 엑셀 행 최종 전송 Command (POST /submit)
 */
export interface ExcelReqInfoSubmitCommand {
  excelReqInfoIds: string[]
}

/**
 * 엑셀 행 재검증(수정 후 저장) Command (POST /revalidate)
 * - 수정된 행만 골라서 보냄 (부하 감소)
 */
export interface ExcelReqInfoRevalidateRowCommand {
  excelReqInfoId: string
  rowNo: number
  cells: Record<number, string>
}

export interface ExcelReqInfoRevalidateCommand {
  excelInfoId: string
  rows: ExcelReqInfoRevalidateRowCommand[]
}

export interface ExcelReqInfoRowResponse {
  rowNo: number
  procStatCd: string
  errMsg?: string | null
  payload: string
}

export interface ExcelReqInfoRevalidateResponse {
  summary: { totalRowCount: number; successRowCount: number; failRowCount: number }
  rows: ExcelReqInfoRowResponse[]
}

/**
 * 엑셀 의뢰 등록 Command (POST /register)
 * - 개별 의뢰를 rbs_patient에 직접 등록
 */
export interface ExcelReqInfoRegisterCommand {
  excelInfoId: string
  excelReqInfoId: string
  custCd: string
  directAcctCd: string
  patNm: string
  hospChartNo?: string | null
  patGenderCd?: string | null
  patRrn1?: string | null
  patRrn2?: string | null
  patAge?: number | null
  patBday?: string | null // "YYYY-MM-DD" 형식
  patEmail?: string | null
  directAcctBar?: string | null
  mediSbjtNm?: string | null
  drNm?: string | null
  sikRoom?: string | null
  memo?: string | null
  tstReqDt?: string | null // "YYYY-MM-DD" 형식, 없으면 서버에서 오늘 날짜 사용
  spcmTakeDt?: string | null // ISO DateTime 형식
  tstReqDivCd?: string // 기본값: "RQDV_NR"
  reportLanCd?: string // 기본값: "LG_KO"
  tstItems: TstItemRegisterCommand[]
  refItems?: RefItemRegisterCommand[] | null
}

/**
 * 검사항목 등록 Command
 */
export interface TstItemRegisterCommand {
  tstCd: string
  spcmCd?: string | null
}

/**
 * 참조항목 등록 Command
 */
export interface RefItemRegisterCommand {
  refCd: string
  refCont: string
}

/**
 * 의뢰 등록 응답 DTO
 */
export interface TstRequestSaveResponse {
  patientId: string
  tstReqDt: string // LocalDate → string
  tstReqNo: number
}

/**
 * 엑셀 의뢰 정보 응답 DTO
 */
export interface ExcelReqInfoResponse {
  excelReqInfoId: string
  excelInfoId: string
  tstReqDt: string // LocalDate → string
  rowNo: number
  procStatCd: string
  errMsg?: string | null
  tstReqNo?: string | null
  payload: string // JSON string
  creator: string
  createDtime: string // LocalDateTime → string
  updater: string
  updateDtime: string // LocalDateTime → string
}

/**
 * 엑셀 의뢰 최종 전송 응답
 */
export interface ExcelReqInfoSubmitResponse {
  successCount: number
  failCount: number
  failedItems: FailedItemDto[]
}

/**
 * 실패 항목 DTO
 */
export interface FailedItemDto {
  excelReqInfoId: string
  rowNo: number
  errMsg: string
}

/**
 * 엑셀 의뢰 검색 파라미터
 */
export interface ExcelReqInfoSearchParam {
  custCd?: string
  startUploadDt?: string
  endUploadDt?: string
  custNm?: string
  procStatCd?: string
  page?: number
  size?: number
}

/**
 * 엑셀 의뢰 목록 응답 DTO
 */
export interface ExcelReqInfoListResponse {
  excelReqInfoId: string
}

/**
 * 엑셀 파싱 결과 (프론트 전용)
 */
export interface ExcelParseResult {
  rows: Array<Record<string, any>> // 파싱된 엑셀 행
  fileName: string
  fileSize: number
}

/**
 * 프론트엔드 UI용 엑셀 행 데이터
 */
export interface ExcelReqRow extends ExcelReqInfoResponse {
  _uiKey: string // UI 추적용 임시 키
  _isNew?: boolean // 신규 행 여부 (UI용)
  _isModified?: boolean // 수정된 행 여부 (UI용)
  _parsedPayload?: Partial<TstRequestPayload> // 파싱된 payload (UI 표시용, 부분 객체 허용)
  _rawRow?: any[] // 엑셀 원본 행 데이터 (UI 동적 컬럼 표시용)
}

/**
 * 엑셀 파일 정보 (업로드 파일 메타)
 */
export interface ExcelFileInfo {
  _uiKey: string
  file: File
  excelInfoId?: string // 서버 업로드 후 받는 ID
  selected: boolean // 선택 여부
  status: 'pending' | 'uploading' | 'uploaded' | 'error'
  errorMessage?: string
}

/**
 * 엑셀 업로드 및 파싱 요청 Command
 */
export interface ExcelInfoProcessCommand {
  custCd: string
  atchFileGrupId: string
}

/**
 * 엑셀 업로드 및 파싱 처리 결과 응답 DTO
 */
export interface ProcessUploadResponse {
  excelInfoId: string
  summary: ProcessUploadSummary
  rows: ProcessUploadRow[]
}

/**
 * 엑셀 처리 요약 정보
 */
export interface ProcessUploadSummary {
  totalRowCount: number
  successRowCount: number
  failRowCount: number
}

/**
 * 엑셀 처리 행별 결과
 */
export interface ProcessUploadRow {
  excelReqInfoId: string
  rowNo: number
  procStatCd: string
  errMsg?: string | null
  payload: string // 화면 표시에 필요한 최소 데이터 포함
}

export interface ExcelInfoResponse {
  excelInfoId: string | null
  custCd: string
  reqCreateYn: boolean
  reqCreateDtime: string | null // LocalDateTime -> string
  reqCreatorId: string | null
  uploadFileNm: string
  uploadFilePath: string
  saveFileNm: string
  uploadDtime: string // LocalDateTime -> string
  uploadUserId: string
  fileExt: string
  fileSize: number
  atchFileGrupId: string | null
  creator: string
  createDtime: string // LocalDateTime -> string
  updater: string
  updateDtime: string // LocalDateTime -> string
}

/**
 * 엑셀 파일 정보 삭제 응답 DTO
 */
export interface ExcelInfoDeleteResponse {
  deletedCount: number
  skippedCount: number
  skippedItems: SkippedItem[]
}

/**
 * 삭제 스킵 항목 DTO
 */
export interface SkippedItem {
  excelInfoId: string
  reason: string
}

/**
 * 고객 검사코드 일괄 유효성 검사 요청 DTO
 */
export interface ValidateTstMappingRequest {
  custCd: string
  tstCds: string[]
}

/**
 * 고객 검사코드 일괄 유효성 검사 응답 DTO
 */
export interface ValidateTstMappingResponse {
  invalidCodes: string[]
}

/**
 * IF 필드 정보 응답 DTO (if_field_exps 포함)
 */
export interface IfFieldInfoResponse {
  ifFieldInfoId: string
  ifFieldNm: string
  ifFieldColNm?: string
  ifFieldDesc?: string
  colType?: string // CT_DIRECT, CT_REF, CT_TST
  targetPath?: string // patNm, refItems[].refCd:refCont 등
  statDtlCd?: string // TA0001 등 (CT_REF용)
  ifFieldExps?: string // 정규식 또는 기존 변환식
  colIdx?: number // col_idx (scs_if_conf_info에서 조인)
}
