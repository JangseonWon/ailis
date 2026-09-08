import { bool } from 'yup'

type TestItemSearchParam = {
  deptCd?: string
  tstLargeCateCd?: string
  tstMediumCateCd?: string
  useYn?: boolean
  keyword?: string
}

type TestItemListResponse = {
  tstCd: string
  tstNm: string
  tstLargeCateCd: string
  tstLargeCateNm: string
  useYn: boolean
  tstSubYn: boolean
  deptNm: string | null
}

type TestItemResponse = {
  tstCd: string
  tstLargeCateCd: string
  tstMediumCateCd: string
  startDt: string
  endDt: string
  useYn: boolean
  reqPossYn: boolean
  webKorYn: boolean
  webEngYn: boolean
  tstNm: string
  tstAbbrNm: string
  tstEngNm: string
  tstEngAbbrNm: string
  tstIntNm?: string
  rstTypeShortYn: boolean
  rstTypeLongYn: boolean
  rstTypeFileYn: boolean
  rstTypeUrlYn: boolean
  diseaseCd?: string
  tstMethodCd?: string
  refVal?: string
  engRefVal?: string
  clncSgnf?: string
  engClncSgnf?: string
  tstDesc?: string
  tstEngDesc?: string
  tstDayweek?: string
  tstTatday?: number
  insuApplyCd?: string
  insuCd?: string
  insuCateNo?: string
  tstSubYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

type TestItemRegisterRequest = {
  tstCd: string
  tstLargeCateCd: string
  tstMediumCateCd: string
  startDt: string
  endDt: string
  useYn: boolean
  reqPossYn: boolean
  webKorYn: boolean
  webEngYn: boolean
  tstNm: string
  tstAbbrNm: string
  tstEngNm: string
  tstEngAbbrNm: string
  tstIntNm?: string
  rstTypeShortYn: boolean
  rstTypeLongYn: boolean
  rstTypeFileYn: boolean
  rstTypeUrlYn: boolean
  diseaseCd?: string
  tstMethodCd?: string
  refVal?: string
  engRefVal?: string
  clncSgnf?: string
  engClncSgnf?: string
  tstDesc?: string
  tstEngDesc?: string
  tstDayweek?: string
  tstTatday?: number
  insuApplyCd?: string
  insuCd?: string
  insuCateNo?: string
  tstSubYn: boolean
}

type TestItemUpdateRequest = {
  tstLargeCateCd: string
  tstMediumCateCd: string
  startDt: string
  endDt: string
  useYn: boolean
  reqPossYn: boolean
  webKorYn: boolean
  webEngYn: boolean
  tstNm: string
  tstAbbrNm: string
  tstEngNm: string
  tstEngAbbrNm: string
  tstIntNm?: string
  rstTypeShortYn: boolean
  rstTypeLongYn: boolean
  rstTypeFileYn: boolean
  rstTypeUrlYn: boolean
  diseaseCd?: string
  tstMethodCd?: string
  refVal?: string
  engRefVal?: string
  clncSgnf?: string
  engClncSgnf?: string
  tstDesc?: string
  tstEngDesc?: string
  tstDayweek?: string
  tstTatday?: number
  insuApplyCd?: string
  insuCd?: string
  insuCateNo?: string
  tstSubYn: boolean
  updateReason?: string
}

type TestItemRefRequest = {
  refCateCd?: string
  tstCd: string
}

type TestItemRefResponse = {
  refItemId: string
  tstCd: string
  refCd: string
  refCateCd?: string
  sortOrder?: number
  refNm: string
  estlYn: boolean
}

type TestItemRefItemResponse = {
  refItemId: string
  tstCd: string
  refCd: string
  estlYn: boolean
  sortOrder: number
  creator: string
  createDtime: string
  updater?: string
  updateDtime?: string
}

type TestItemRefItemRegisterRequest = {
  tstCd: string
  refCd: string
  estlYn: boolean
  sortOrder: number
}

type TestItemRefItemUpdateRequest = {
  estlYn: boolean
  sortOrder: number
}

type TestItemRefDetailResponse = {
  refItemId: string
  refCateCd: string
  tstCd: string
  refCd: string
  refNm: string
  refType: string
  refSize?: number
  sortOrder?: number
  estlYn: boolean
}

type TestItemSpecimenListResponse = {
  spcmId: string
  tstCd: string
  spcmCd: string
  spcmNm: string
  sortOrder: number
  estlYn: boolean
  creator: string
  createDtime: string
  updater?: string
  updateDtime?: string
}
type TestItemSpecimenResponse = {
  spcmId: string
  tstCd: string
  spcmCd: string
  spcmCateCd?: string
  sortOrder: number
  estlYn: boolean
  takeQnty: string
  engTakeQnty: string
  useQnty: string
  engUseQnty: string
  strgMethod: string
  engStrgMethod: string
  spcmStbl?: string
  engSpcmStbl?: string
  takeMethod?: string
  engTakeMethod?: string
  spcmDesc: string
  engDesc?: string
  caution: string
  engCaution: string
  spcmCntnCd: string
  creator: string
  createDtime: string
  updater: string | null
  updateDtime: string
}
type TestItemSpecimenRegisterRequest = {
  tstCd: string
  spcmCd: string
  sortOrder?: number
  estlYn: boolean
  takeQnty?: string
  engTakeQnty?: string
  useQnty?: string
  engUseQnty?: string
  strgMethod?: string
  engStrgMethod?: string
  spcmStbl?: string
  engSpcmStbl?: string
  takeMethod?: string
  engTakeMethod?: string
  spcmDesc?: string
  engDesc?: string
  caution?: string
  engCaution?: string
  spcmCntnCd?: string
}

type TestItemSpecimenUpdateRequest = {
  sortOrder: number
  estlYn: boolean
  takeQnty: string
  engTakeQnty: string
  useQnty: string
  engUseQnty: string
  strgMethod: string
  engStrgMethod: string
  spcmStbl?: string
  engSpcmStbl?: string
  takeMethod?: string
  engTakeMethod?: string
  spcmDesc: string
  engDesc?: string
  caution: string
  engCaution: string
  spcmCntnCd: string
  updateReason?: string
}

type TestItemGeneRegisterRequest = {
  tstCd?: string
  geneCd: string
}

export type ExcelGeneRegisterCommand = {
  geneCd: string
}

export type ExcelGeneValidationError = {
  rowNumber: number
  geneCd: string
  errorMessage: string
}

export type ExcelGeneValidationResponse = {
  isValid: boolean
  totalCount: number
  validCount: number
  invalidCount: number
  errors: ExcelGeneValidationError[]
}
type TestGeneRequest = {
  tstCd: string
  keyword?: string
}

type TestItemGeneListRequest = {
  tstCd: string
  keyword?: string
}

type TestGeneResponse = {
  geneCd: string
  geneNm: string
  sortOrder: number
  creator: string
  createDtime: string
  updater: string
  updateDetime: string
}

type TestItemGeneResponse = {
  itemGeneId: string
  tstCd: string
  geneCd: string
  geneNm?: string
  creator: string
  createDtime: string
}

type TestItemLogsSearchParam = {
  tstCd: string
}

type TestItemLogsResponse = {
  itemHstId: string
  hstDesc: string
  tstCd: string
  tstNm: string
  editContents: string
  editBy: string
  editAt: string
}

type TestItemSpecimenLogsSearchParam = {
  tstCd: string
  spcmCd: string
}

type TestItemSpecimenLogsResponse = {
  spcmHstId: string
  hstDesc: string
  tstCd: string
  spcmCd: string
  editContents: string
  editBy: string
  editAt: string
}

type TestItemEssentialDocListResponse = {
  itemEstlDocId: string
  tstCd: string
  docCd: string
  docDivCd: string
  docNm: string
}

type TestItemEssentialDocDetailResponse = {
  itemEstlDocId: string
  tstCd: string
  docCd: string
  docDivCd: string
  docNm: string
  docEngNm: string
  docFileId: string
  docEngFileId: string
}

type TestItemEssentialDocResponse = {
  itemEstlDocId: string
  tstCd: string
  docCd: string
  creator: string
  createDtime: string
  updater?: string
  updateDtime?: string
}

type TestItemEssentialDocRegisterRequest = {
  tstCd: string
  docCd: string
}

type TestItemEssentialDocUpdateRequest = {
  docCd: string
}

type TestItemSubResponse = {
  itemSubId: string
  tstCd: string
  tstSubCd: string
  startDt: string
  endDt: string
  useYn: boolean
  tstSubNm: string
  tstSubAbbrNm: string
  tstSubEngNm: string
  tstSubEngAbbrNm: string
  tstSubIntNm?: string
  rstTypeShortYn: boolean
  rstTypeLongYn: boolean
  rstTypeFileYn: boolean
  rstTypeUrlYn: boolean
  refVal?: string
  engRefVal?: string
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

type TestItemSubRegisterRequest = {
  tstCd: string
  tstSubCd: string
  startDt: string
  endDt?: string
  useYn?: boolean
  tstSubNm: string
  tstSubAbbrNm: string
  tstSubEngNm: string
  tstSubEngAbbrNm: string
  tstSubIntNm?: string
  rstTypeShortYn: boolean
  rstTypeLongYn: boolean
  rstTypeFileYn: boolean
  rstTypeUrlYn: boolean
  refVal?: string
  engRefVal?: string
}

type TestItemSubUpdateRequest = {
  startDt: string
  endDt: string
  useYn: boolean
  tstSubNm: string
  tstSubAbbrNm: string
  tstSubEngNm: string
  tstSubEngAbbrNm: string
  tstSubIntNm?: string
  rstTypeShortYn: boolean
  rstTypeLongYn: boolean
  rstTypeFileYn: boolean
  rstTypeUrlYn: boolean
  refVal?: string
  engRefVal?: string
}

export type {
  TestItemSearchParam,
  TestItemListResponse,
  TestItemResponse,
  TestItemRegisterRequest,
  TestItemUpdateRequest,
  TestItemRefRequest,
  TestItemRefResponse,
  TestItemRefItemResponse,
  TestItemRefItemRegisterRequest,
  TestItemRefItemUpdateRequest,
  TestItemRefDetailResponse,
  TestItemSpecimenListResponse,
  TestItemSpecimenResponse,
  TestItemSpecimenRegisterRequest,
  TestItemSpecimenUpdateRequest,
  TestItemGeneRegisterRequest,
  TestItemGeneResponse,
  TestItemGeneListRequest,
  TestGeneRequest,
  TestGeneResponse,
  TestItemLogsSearchParam,
  TestItemLogsResponse,
  TestItemSpecimenLogsSearchParam,
  TestItemSpecimenLogsResponse,
  TestItemEssentialDocListResponse,
  TestItemEssentialDocDetailResponse,
  TestItemEssentialDocResponse,
  TestItemEssentialDocRegisterRequest,
  TestItemEssentialDocUpdateRequest,
  TestItemSubResponse,
  TestItemSubRegisterRequest,
  TestItemSubUpdateRequest,
}
