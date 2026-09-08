type TestCodeMappingResponse = {
  custTstCdMpgId: string
  custMstId?: string
  custCd: string
  custNm?: string
  custTstCd: string
  custSubTstCd?: string
  custTstNm?: string
  tstCd?: string
  tstNm?: string
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

type TestCodeMappingSearchParam = {
  custCd?: string
  custCdNm?: string
  custTstCd?: string
  custTstNm?: string
  tstCd?: string
  tstNm?: string
}

type TestCdAutoCompleteSearchParam = {
  keyword?: string // tst-service api param
}

type TestCodeMappingCommand = {
  custMstId?: string
  custCd: string
  custTstCd: string
  custSubTstCd?: string
  custTstNm?: string
  tstCd?: string
  tstNm?: string
}

type TestCodeValidByExcel = {
  custCd: string
  tstCd: string
  validCustCd: boolean
  validTstCd: boolean
}

type TestCdAutoCompleteResponse = {
  tstCd?: string
  tstNm?: string
}

export type {
  TestCodeMappingSearchParam,
  TestCdAutoCompleteSearchParam,
  TestCodeMappingResponse,
  TestCodeMappingCommand,
  TestCodeValidByExcel,
  TestCdAutoCompleteResponse,
}
