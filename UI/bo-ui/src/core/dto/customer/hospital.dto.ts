import { PageParams } from '@/core/dto/shared/shared.dto'

type HospitalSearchParam = PageParams & {
  careInstNm: string | undefined
}

type HospitalMstResponse = {
  careInstId: string
  careInstNm: string | null
  asrtCd: string | null // 종별코드
  zipcd: string | null // 우편번호
  addr: string | null
  telno: string | null
}

type HospitalDetailResponse = {
  careInstId: string
  /** 요양기관번호 (심평원 ID) */
  encpCareInstNo: string
  /** 요양기관번호 (심평원 ID, nullable) */
  careInstNo: string | null
  /** 요양기관명 */
  careInstNm: string
  /** 종별 코드 */
  asrtCd: string | null
  /** 설립 구분명 */
  estbDivNm: string | null
  /** 시도 코드 */
  sidoCd: string | null
  /** 시도명 */
  sidoNm: string | null
  /** 시군구 코드 */
  sgguCd: string | null
  /** 시군구명 */
  sgguNm: string | null
  /** 읍면동 */
  emd: string | null
  /** 우편번호 */
  zipcd: string | null
  /** 주소 */
  addr: string | null
  /** 전화번호 */
  telno: string | null
  /** 홈페이지 URL */
  hpUrl: string | null
  /** 개설일자 */
  openDt: string | null
  /** 폐쇄일자 */
  closeDt: string | null
  /** 의사 수 */
  drCnt: number | null
  /** 병상 수 */
  sickbedCnt: number | null
  /** 지도 좌표 X (경도, map_codn_x) */
  mapCodnX: number | null
  /** 지도 좌표 Y (위도, map_codn_y) */
  mapCodnY: number | null
  /** 사용 여부 */
  useYn: boolean

  /** 생성자 */
  creator: string
  /** 생성 일시 */
  createDtime: string // LocalDateTime
  /** 수정자 */
  updater: string
  /** 수정 일시 */
  updateDtime: string // LocalDateTime
}

type HospitalMediSbjtResponse = {
  /** 진료 과목 ID (Primary Key) */
  hospMediSbjtId: number | null
  /** 병원 관리 ID */
  careInstId: string | null
  /** 진료 과목 코드 */
  mediSbjtCd: string
  /** 진료 과목명 */
  mediSbjtNm: string | null
  /** 진료 과목 전문의 수 */
  mediSbjtMdspCnt: number | null
  /** 전공의 수 */
  selcareDrCnt: number | null
  /** 사용 여부 */
  useYn: boolean

  /** 생성자 */
  creator: string
  /** 생성 일시 */
  createDtime: string // LocalDateTime
  /** 수정자 */
  updater: string
  /** 수정 일시 */
  updateDtime: string // LocalDateTime
}

type HospitalDeviceResponse = {
  /** 장비 ID (Primary Key) */
  hospDeviceId: number | null
  /** 병원 관리 ID */
  careInstId: string | null
  /** 장비 코드 */
  deviceCd: string
  /** 장비 명 */
  deviceNm: string | null
  /** 장비 수량 */
  deviceCnt: number | null
  /** 사용 여부 */
  useYn: boolean

  /** 생성자 */
  creator: string
  /** 생성 일시 */
  createDtime: string // LocalDateTime
  /** 수정자 */
  updater: string
  /** 수정 일시 */
  updateDtime: string // LocalDateTime
}

export type {
  HospitalSearchParam,
  HospitalMstResponse,
  HospitalDetailResponse,
  HospitalMediSbjtResponse,
  HospitalDeviceResponse,
}
