type SystemCodeResponse = {
  cd: string
  cdNm: string
  cdDesc?: string
  cateCd?: string
  depth: number
  upCd?: string
  sortOrder: number
  etc1?: string
  etc2?: string
  etc3?: string
  remark?: string
  useYn: boolean
}

type SysCodeSearchParam = {
  cdNm?: string
  cd?: string
  cateCd?: string
  useYN: boolean
}

type SysCodeRegisterCommand = {
  cd: string
  cdNm: string
  cdDesc?: string
  cateCd?: string
  depth: number
  upCd?: string
  sortOrder: number
  etc1?: string
  etc2?: string
  etc3?: string
  remark?: string
  useYn: boolean
}

type SysCodeUpdateCommand = {
  cdNm: string
  cdDesc?: string
  cateCd?: string
  depth: number;
  upCd?: string
  sortOrder: number
  etc1?: string
  etc2?: string
  etc3?: string
  remark?: string
  useYn: boolean
}

type SystemCodeMap = {
  [upCd: string]: SystemCodeResponse[]
}

type SysCodeAutoCompleteParam = {
  keyword?: string
}

type SysCodeAutoCompleteResponse = {
  cd: string
  cdNm: string
}

export type {
  SystemCodeResponse,
  SystemCodeMap,
  SysCodeSearchParam,
  SysCodeRegisterCommand,
  SysCodeUpdateCommand,
  SysCodeAutoCompleteParam,
  SysCodeAutoCompleteResponse
}
