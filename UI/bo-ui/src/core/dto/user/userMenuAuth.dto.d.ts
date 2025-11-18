import { PageParams } from '@/core/dto/shared/shared.dto'

/**
 * 사용자 메뉴 권한 목록 조회 파라미터
 */
export interface UserMenuAuthSearchParam extends PageParams {
  userNm?: string
  menuNm?: string
}

/**
 * 사용자 메뉴 권한 응답
 */
export interface UserMenuAuthResponse {
  userId: string
  userNm: string
  deptCd: string
  programId: number
  programNm: string
  menuNm: string
  roleCd: string
  regCreator: string
  regCreateDtime: string
}
