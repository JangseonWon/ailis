type BusinessCodeResponse = {
  cateCd: string
  cateNm?: string
  bzDivCd?: string
  cateDesc?: string
  useYn?: boolean
  confVal?: BzStndConfType[]
  creator?: string
  updater?: string
  createDtime?: string
  updateDtime?: string
}

type BusinessCodeSearchParam = {
  cateNm?: string
  cateCd?: string
  useYn?: boolean
  bizType?: string
}

type BusinessCodeRegisterCommand = {
  cateCd: string
  cateNm?: string
  bzDivCd?: string
  cateDesc?: string
  useYn?: boolean
}

type BusinessCodeUpdateCommand = {
  cateCd: string
  cateNm?: string
  bzDivCd?: string
  cateDesc?: string
  confVal?: BzStndConfType[]
  useYn?: boolean
}

type BzStndConfType = {
  colName: string
  type: string
  size: number
  useYn: boolean
  requiredYn: boolean
  searchable: boolean
  orderNum: number
}

// BzVal 타입 정의
type BzValResponse = {
  bzValId: string
  cateCd: string
  itemVal01?: string | null
  itemVal02?: string | null
  itemVal03?: string | null
  itemVal04?: string | null
  itemVal05?: string | null
  itemVal06?: string | null
  itemVal07?: string | null
  itemVal08?: string | null
  itemVal09?: string | null
  itemVal10?: string | null
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

type BzValSearchParam = {
  keyword?: string
  cateCd?: string
  // 평탄화된 검색 필드 (최대 10개)
  itemVal01?: string
  itemVal02?: string
  itemVal03?: string
  itemVal04?: string
  itemVal05?: string
  itemVal06?: string
  itemVal07?: string
  itemVal08?: string
  itemVal09?: string
  itemVal10?: string
}

type BzValCreateCommand = {
  cateCd: string
  itemVal01?: string | null
  itemVal02?: string | null
  itemVal03?: string | null
  itemVal04?: string | null
  itemVal05?: string | null
  itemVal06?: string | null
  itemVal07?: string | null
  itemVal08?: string | null
  itemVal09?: string | null
  itemVal10?: string | null
}

type BzValUpdateCommand = {
  cateCd: string
  itemVal01?: string | null
  itemVal02?: string | null
  itemVal03?: string | null
  itemVal04?: string | null
  itemVal05?: string | null
  itemVal06?: string | null
  itemVal07?: string | null
  itemVal08?: string | null
  itemVal09?: string | null
  itemVal10?: string | null
}

export type {
  BusinessCodeResponse,
  BusinessCodeSearchParam,
  BusinessCodeRegisterCommand,
  BusinessCodeUpdateCommand,
  BzStndConfType,
  BzValResponse,
  BzValSearchParam,
  BzValCreateCommand,
  BzValUpdateCommand,
}
