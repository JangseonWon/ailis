// ==================== TestReference Types ====================

type TestReferenceResponse = {
  refCd: string
  refCateCd: string
  useYn: boolean
  refNm: string
  refAbbrNm: string
  refEngNm: string
  refEngAbbrNm: string
  sortOrder: number
  refType: string
  refSize: number
  rangeChkYn: boolean
  refMinVal: number
  refMaxVal: number
  dataFormat: string
  dftData: string
  dftEngData: string
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

type TestReferenceSearchParam = {
  refCateCd?: string
  useYn?: boolean
  refNm?: string
}

type TestReferenceRegisterRequest = {
  refCd: string
  refCateCd: string
  useYn: boolean
  refNm: string
  refAbbrNm: string
  refEngNm: string
  refEngAbbrNm: string
  sortOrder: number
  refType: string
  refSize: number
  rangeChkYn: boolean
  refMinVal: number
  refMaxVal: number
  dataFormat: string
  dftData: string
  dftEngData: string
}

type TestReferenceUpdateRequest = {
  refCateCd: string
  useYn: boolean
  refNm: string
  refAbbrNm: string
  refEngNm: string
  refEngAbbrNm: string
  sortOrder: number
  refType: string
  refSize: number
  rangeChkYn: boolean
  refMinVal: number
  refMaxVal: number
  dataFormat: string
  dftData: string
  dftEngData: string
}

type TestReferenceAutoCompleteParam = {
  refCdNm: string,
}

type TestReferenceAutoCompleteResponse = {
  refCd: string,
  refNm: string,
  refType: string,
  refSize: number
}

// ==================== TestReferenceGroup Types ====================

type TestReferenceGroupResponse = {
  refGroupCd: string
  refNm: string
  refAbbrNm: string
  refEngNm: string
  refEngAbbrNm: string
  sortOrder: number
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

type TestReferenceGroupRegisterRequest = {
  refNm: string
  refAbbrNm: string
  refEngNm: string
  refEngAbbrNm: string
  sortOrder: number
}

type TestReferenceGroupUpdateRequest = {
  refNm: string
  refAbbrNm: string
  refEngNm: string
  refEngAbbrNm: string
  sortOrder: number
}

// ==================== TestReferenceGroupItem Types ====================

type TestReferenceGroupItemResponse = {
  tstRefGroupItemId: string
  refGroupCd: string
  refCd: string
  sortOrder: number
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

type TestReferenceGroupItemRegisterRequest = {
  refGroupCd: string
  refCd: string
  sortOrder: number
}

type TestReferenceGroupItemUpdateRequest = {
  refGroupCd: string
  refCd: string
  sortOrder: number
}

export type {
  TestReferenceResponse,
  TestReferenceSearchParam,
  TestReferenceRegisterRequest,
  TestReferenceUpdateRequest,
  TestReferenceAutoCompleteParam,
  TestReferenceAutoCompleteResponse,
  TestReferenceGroupResponse,
  TestReferenceGroupRegisterRequest,
  TestReferenceGroupUpdateRequest,
  TestReferenceGroupItemResponse,
  TestReferenceGroupItemRegisterRequest,
  TestReferenceGroupItemUpdateRequest,
}
