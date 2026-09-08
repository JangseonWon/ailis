export interface MediumCateCdResDto {
  tstCateId?: number
  tstLargeCateCd?: string // 검사 대분류 코드
  tstMediumCateCd?: string // 검사 중분류 코드
  cateNm?: string // 분류명
  cateAbbrNm?: string // 분류명_약어
  cateEngNm?: string // 분류명_영문
  cateEngAbbrNm?: string // 분류명_영문_약어
  useYn?: boolean // 사용여부
  sortOrder?: number // 정렬 순서
}

export interface TstCategoryRegisterReqDto {
  tstLargeCateCd?: string
  tstMediumCateCd?: string
  cateNm?: string
  cateAbbrNm?: string
  cateEngNm?: string
  cateEngAbbrNm?: string
  useYn?: boolean
  sortOrder?: number
}

export interface TestCategoryUpdateReqDto {
  tstCateId: string
  cateNm?: string
  cateAbbrNm?: string
  cateEngNm?: string
  cateEngAbbrNm?: string
  useYn?: boolean
  sortOrder?: number
}
