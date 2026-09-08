// 검체 검색 파라미터
export interface SpecimenSearchParam {
  spcmNm?: string // 검체명
  spcmCateCd?: string // 검체분류코드
}

// 검체 응답
export interface SpecimenResponse {
  spcmCd: string // 검체코드 (PK)
  spcmCateCd: string | null // 검체분류코드
  useYn: boolean // 사용여부
  spcmNm: string // 검체명(한글)
  spcmAbbrNm: string | null // 검체약어명
  spcmEngNm: string // 검체명(영문)
  spcmEngAbbrNm: string | null // 검체영문약어명
  collAmt: string | null // 채취량(한글)
  engCollAmt: string | null // 채취량(영문)
  spcmStrg: string | null // 보관방법(한글)
  engSpcmStrg: string | null // 보관방법(영문)
  spcmSafe: string | null // 안전성(한글)
  engSpcmSafe: string | null // 안전성(영문)
  caution: string | null // 주의사항(한글)
  engCaution: string | null // 주의사항(영문)
  ref: string | null // 참고(한글)
  engRef: string | null // 참고(영문)
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

// 검체 등록 요청
export interface SpecimenRegisterCommand {
  spcmCd: string // 검체코드 (사용자 입력)
  spcmCateCd: string | null // 검체분류코드
  useYn: boolean // 사용여부
  spcmNm: string // 검체명(한글)
  spcmAbbrNm: string | null // 검체약어명
  spcmEngNm: string // 검체명(영문)
  spcmEngAbbrNm: string | null // 검체영문약어명
}

// 검체 수정 요청 (spcmCd 제외)
export interface SpecimenUpdateCommand {
  spcmCateCd: string | null
  useYn: boolean
  spcmNm: string
  spcmAbbrNm: string | null
  spcmEngNm: string
  spcmEngAbbrNm: string | null
  collAmt: string | null
  engCollAmt: string | null
  spcmStrg: string | null
  engSpcmStrg: string | null
  spcmSafe: string | null
  engSpcmSafe: string | null
  caution: string | null
  engCaution: string | null
  ref: string | null
  engRef: string | null
}
