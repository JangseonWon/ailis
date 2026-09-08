export interface IfFieldInfoResponse {
  ifFieldInfoId: string
  ifFieldNm?: string
  ifFieldColNm?: string
  colType?: string // CT_DIRECT | CT_REF | CT_TST
  targetPath?: string
  statDtlCd?: string
  ifFieldExps?: string
  colIdx?: number
}

export interface ExcelInfoResponse {
  excelInfoId: string
  custCd: string
  reqCreateYn: boolean
  reqCreatorId?: string
  reqCreateDtime?: string
  uploadFileNm: string
  uploadDtime: string
  uploadUserId: string
  fileExt: string
  atchFileGrupId?: string
}

export interface ExcelProcessUploadResponse {
  excelInfoId: string
  summary: { totalRowCount: number; successRowCount: number; failRowCount: number }
  rows: ExcelReqInfoRowResponse[]
}

export interface ErrEntry {
  code: string
  msg: string
  args: string[]
}

export interface ExcelReqInfoRowResponse {
  excelReqInfoId: string
  rowNo: number
  procStatCd: string // VALID_OK | VALID_FAIL | ERROR
  errMsg?: string
  payload: string // JSON string
}

export interface ExcelReqInfoRowInfo {
  excelReqInfoId: string
  tstReqDt: string
  rowNo: number
  procStatCd: string
  errMsg?: string
  tstReqNo?: string | null
  payload: string
  excelInfoId: string
}

export interface ExcelReqInfoRegisterCommand {
  excelInfoId: string
  custCd: string
  directAcctCd: string
  patNm: string
  hospChartNo?: string
  patGenderCd?: string
  patRrn1?: string
  patAge?: number
  patBday?: string
  mediSbjtNm?: string
  drNm?: string
  sikRoom?: string
  memo?: string
  spcmTakeDt?: string
  tstReqDivCd: string
  tstReqStatCd?: string
  reportLanCd: string
  tstItems: { tstCd: string; spcmCd?: string }[]
  refItems?: { refCd: string; refCont: string }[]
  awbCom?: string
  awbNo?: string
}

export interface TstRequestSaveResponse {
  patientId: string
  tstReqDt: string
  tstReqNo: number
}

/**
 * 엑셀 행 재검증(수정 후 저장) Command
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

export interface ExcelReqInfoRevalidateResponse {
  summary: { totalRowCount: number; successRowCount: number; failRowCount: number }
  rows: ExcelReqInfoRowResponse[]
}
