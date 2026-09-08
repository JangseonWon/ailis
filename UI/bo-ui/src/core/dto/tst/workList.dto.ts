export type WorkListSearchParam = {
  wrklistCd?: string
  wrklistCdLike?: string
  wrklistNm?: string
  useYn?: boolean
}

export type WorkFormValue = {
  wrklistCd: string
  useYn: boolean
  startDt: string
  endDt: string
  wrklistNm: string
}

export type WorkItemFormValue = {
  wrklistItmId?: string | null
  tstCd: string
  tstNm: string
  spcmCd: string
  spcmNm: string
  tstOption: string
}

export type CodeOption = {
  label: string
  value: string
}

export type WorkListResponse = {
  wrklistCd: string
  useYn: boolean
  startDt: string
  endDt: string
  wrklistNm?: string | null
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export type WorkListRegisterRequest = {
  wrklistCd: string
  useYn: boolean
  startDt: string
  endDt: string
  wrklistNm?: string | null
}

export type WorkListUpdateRequest = {
  useYn: boolean
  startDt: string
  endDt: string
  wrklistNm?: string | null
}

export type WorkListItemRegisterRequest = {
  tstCd: string
  spcmCd?: string | null
  tstOption?: string | null
  wrklistCd: string
}

export type WorkListItemUpdateRequest = {
  tstCd: string
  spcmCd?: string | null
  tstOption?: string | null
}

export type WorkListItemResponse = {
  wrklistItmId: string
  wrklistCd: string
  tstCd: string
  spcmCd?: string | null
  tstOption?: string | null
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

export type WorkListItemDetailResponse = {
  wrklistItmId: string
  wrklistCd: string
  tstCd: string
  tstNm?: string | null
  spcmCd?: string | null
  spcmNm?: string | null
  tstOption?: string | null
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}
