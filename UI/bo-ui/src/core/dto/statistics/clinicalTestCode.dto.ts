export type ClinicalTestCodeSearchParam = {
  tstCd?: string | null
  tstNm?: string | null
  partCd?: string | null
  tstStatCd?: string | null
  useYn?: string | null
  startDt?: string | null
  endDt?: string | null
}

export type ClinicalTestCodeResponse = {
  tstCd: string
  useYn: boolean | null
  tstNm: string | null
  spcmInfo: string | null
  partNm: string | null
  tstMethodNm: string | null
  tstStatNm: string | null
  tstStatNm2: string | null
  tstDayweek: string | null
  tatDay: number | null
  tatHour: number | null
  outsourceYn: boolean | null
  takeQnty: string | null
  tstGuide: string | null
  stndPrice: number | null
  supval: number | null
  addtax: number | null
}
