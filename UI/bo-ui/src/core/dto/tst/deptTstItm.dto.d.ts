// bbs_dept_group
export interface DeptGrpResDto {
  deptGroupId: string
  deptCd: string
  tstCateCd: string
  tstCateNm: string
  updateAuthCd: string
  dupAllowYn: boolean
  sortOrder: number
}

export interface DeptGrpReqDto {
  deptCd?: string
  tstCateCd?: string
  tstCateNm?: string
  updateAuthCd?: string
  dupAllowYn?: boolean
  sortOrder?: number
}

// bbs_dept_grp_itm
export interface DeptGrpItmResDto {
  deptGrpItmId: string
  deptCd?: string
  tstCateCd?: string
  tstCateItemCd: string
  tstCateItemNm: string
  sortOrder: number
  testCount: number
}

export interface DeptGrpItmReqDto {
  deptCd?: string
  tstCateCd: string
  tstCateItemCd: string
  tstCateItemNm: string
  sortOrder: number
}

//bbs_dept_grp_item_tst

export interface DeptGrpItmTstResDto {
  deptGrpItmTstId: string
  deptCd: string
  tstCateCd: string
  tstCateItemCd: string
  tstCd: string
}

export interface DeptGrpItmTstReqDto {
  deptCd?: string
  tstCateCd?: string
  tstCateItemCd?: string
  tstCd?: string
}

// bbs_dept_tst_item
export interface DeptTstItmCateResDto {
  tstLargeCateCd: string
  tstMediumCateCd: string
  cateNm: string
  deptTstItemId: string
  deptCd: string
  tstCd: string
  tstNm: string
  danDivCd: string
  tstDayweek: string
  tstTatday: number
  deptTstDesc?: string
}

export interface DeptTstItmSearchDto {
  deptCd: string
  tstLargeCateCd?: string
  tstMediumCateCd?: string
  keyword?: string
}

// 검사 종목 조회/등록
export interface DeptTestItemDto {
  deptCd: string
  tstCd: string
  danDivCd: string
  tstDayweek: string
  tstTatday: number | null
  deptTstDesc?: string | null
}

// 미지정 검사 종목 req
export interface TestItemSearchParam {
  deptCd: string
  tstLargeCateCd?: string
  tstMediumCateCd?: string
  useYn?: boolean
  tstCateCd?: string
  tstCateItemCd?: string
  keyword?: string
}

// 미지정 검사 종목 res
export interface TestItemSimpleResponse {
  tstCd: string
  tstLargeCateCd: string
  tstMediumCateCd: string
  useYn: boolean
  tstNm: string
}

// 검사 종목 등록 res
export interface RegisterTestItemResponse {
  deptTstItemId: string
  deptCd: string
  tstCd: string
  danDivCd: string
  tstDayweek: string
  tstTatday: number
  deptTstDesc?: string
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}
