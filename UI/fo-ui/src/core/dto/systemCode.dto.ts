export type SystemCodeResponse = {
  cd: string
  cdNm: string
  cateCd?: string
  depth: number
  upCd?: string
  sortOrder: number
  etc1?: string
  etc2?: string
  etc3?: string
}

export type SystemCodeMap = {
  [cateCd: string]: SystemCodeResponse[]
}
