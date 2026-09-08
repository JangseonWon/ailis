export interface TstResultSearchParam {
  tstReqNo?: number
  startDt?: string
  endDt?: string
  page?: number
  size?: number
  dateType?: string
  tstCd?: string
  patNm?: string
  hospChartNo?: string
  patBday?: string
  drNm?: string
  mediSbjtNm?: string
  insuCd?: string
  sortField?: string
  sortDir?: string
}

export interface TstResultTstItemOption {
  tstCd: string
  custTstCd: string | null
  tstNm: string
}

export interface TstResultListResponse {
  tstReqDt: string
  tstReqNo: number
  patNm?: string
  patBday?: string
  patGenderCd?: string
  hospChartNo?: string
  mediSbjtNm?: string
  tstReqStatCd?: string
  deliveryYn?: boolean
}

export interface TstResultDetailResponse {
  tstReqDt: string
  tstReqNo: number
  patNm?: string
  patBday?: string
  hospChartNo?: string
  mediSbjtNm?: string
  drNm?: string
  custCd: string
  custNm?: string
  midReportDtime?: string
  finalReportDtime?: string
}

export interface TstResultMasterResponse {
  tstCd: string
  tstNm: string
  atchGrupId?: string
  custTstCd?: string
}

export interface TstResultSubRstResponse {
  tstSubCd: string
  tstRst?: string
  beforeTstYn?: boolean
  beforeTstDt?: string
  beforeTstRst?: string
}

export interface FileNmPatternResponse {
  pattern: string
  singleZipPattern: string
  batchZipPattern: string
}

export interface TstResultCsvResponse {
  tstReqDt: string
  hospChartNo?: string
  memo?: string
  patNm?: string
  tstCd: string
  tstNm: string
  tstRst?: string
  tstFileCd: string
}
