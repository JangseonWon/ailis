import type { Page } from '@/core/dto/shared.dto'

type TestItemSimpleDto = {
  tstCd: string
  tstNm: string
  insuCd: string | null
  tstDayweek: string | null
  tstTatday: number | null
  isOpenGenome: boolean
  isOpenLabs: boolean
  custTstCd: string | null
  custTstNm: string | null
}

type TestItemSimpleResponse = Page<TestItemSimpleDto>

type TestItemFoDetailDto = {
  tstCd: string
  tstNm: string
  tstMethodCd: string
  tstDayweek: string | null
  tstTatday: number | null
  insuCd: string | null
  insuCateNo: string | null
  clncSgnf: string | null
  takeQnty: string | null
  strgMethod: string | null
  spcmStbl: string | null
  caution: string | null
  specimenInfo: string | null
  stndPrice: number | null
  cntnFileId: string | null
  cntnNm: string | null
}

type TestItemSpecimenSimpleDto = {
  spcmId: string
  tstCd: string
  spcmCd: string
  spcmNm: string | null
  sortOrder: number
  estlYn: boolean
}

type TestItemRefSimpleDto = {
  refItemId: string
  tstCd: string
  refCd: string
  refCateCd: string | null
  sortOrder: number | null
  refNm: string
  refEngNm: string | null
  estlYn: boolean
  refType: string | null
  dataFormat: string | null
  refMinVal: number | null
  refMaxVal: number | null
}

export type { TestItemSimpleDto, TestItemSimpleResponse, TestItemFoDetailDto, TestItemSpecimenSimpleDto, TestItemRefSimpleDto }
