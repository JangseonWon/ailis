// 환율 응답 DTO
export interface ExrtResponse {
  exrtId: number
  stndDt: string // "2025-02-19"
  crcyCd: string // "USD"
  stndExrt: number // 1350.50
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

// 리스트 응답도 단건 구조 재사용
export type ExrtListResponse = ExrtResponse

// 환율 생성 Command
export interface ExrtCommand {
  stndDt: string // "YYYY-MM-DD"
  crcyCd: string
  stndExrt: number
}

// 환율 수정 Command (기준환율만 수정 가능)
export interface ExrtUpdateCommand {
  stndExrt: number
}

// 환율 검색 파라미터 (페이지 정보는 별도에서 관리)
export interface ExrtSearchParam {
  stndDtFrom?: string
  stndDtTo?: string
  crcyCd?: string
}

// DataTable Row (UI용 key 포함)
export interface ExrtRow extends ExrtResponse {
  _uiKey: string
  isCreatedRow?: boolean
}
