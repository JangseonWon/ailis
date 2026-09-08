import { PageParams } from '@/core/dto/shared/shared.dto'

/**
 * 공지사항 목록 조회 파라미터
 */
export interface NoticeSearchParam extends PageParams {
  notiTypeCd?: string
  startDate?: string
  endDate?: string
  creator?: string
  notiTitle?: string
  putupYn?: boolean
}

/**
 * 공지사항 기본 데이터
 */
export interface Notice {
  notiId: number
  notiTypeCd: string
  notiTitle: string
  notiCont: string
  putupYn: boolean
  popNotiYn: boolean
  topPutupStartDt?: string
  topPutupEndDt?: string
  readCnt: number
  rprsImgFileGrupId?: string | null
  notiAtchFileGrupId?: string | null
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
  notiTargetCds: string[]
}

/**
 * 공지사항 목록 응답
 */
export type NoticeResponse = Notice

/**
 * 공지사항 상세 응답
 */
export type NoticeDetailResponse = Notice

/**
 * 공지사항 등록 Command
 */
export interface NoticeRegisterCommand {
  notiTypeCd: string
  notiTitle: string
  notiCont: string
  putupYn: boolean
  popNotiYn: boolean
  topPutupStartDt?: string
  topPutupEndDt?: string
  rprsImgFileGrupId?: string | null
  notiAtchFileGrupId?: string | null
  notiTargetCds: string[]
}

/**
 * 공지사항 수정 Command
 */
export interface NoticeUpdateCommand extends Partial<NoticeRegisterCommand> {}
