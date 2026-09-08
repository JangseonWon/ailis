import {
  HpLoginUserCommand,
  HpLoginUserUpdateCommand,
  HpLoginUserResponse,
} from '@/core/dto/customer/hpLoginUser.dto'
import { Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const hpLoginUserService = {
  // 홈페이지 로그인 사용자 목록 조회 (페이지네이션)
  getHpLoginUserList: (
    custMstId: string,
    params: PageParams
  ): Promise<AxiosResponse<Page<HpLoginUserResponse>>> =>
    api.get(`/api/sals/custs/hp-login-user?custMstId=${custMstId}`, params),

  // 홈페이지 로그인 사용자 생성
  createHpLoginUser: (
    command: HpLoginUserCommand
  ): Promise<AxiosResponse<HpLoginUserResponse>> =>
    api.post(`/api/sals/custs/hp-login-user`, command),

  // 홈페이지 로그인 사용자 수정
  updateHpLoginUser: (
    hpLoginUserId: string,
    command: HpLoginUserUpdateCommand
  ): Promise<AxiosResponse<HpLoginUserResponse>> =>
    api.put(`/api/sals/custs/hp-login-user/${hpLoginUserId}`, command),

  // 홈페이지 로그인 사용자 삭제
  deleteHpLoginUser: (hpLoginUserId: string): Promise<AxiosResponse<void>> =>
    api.remove(`/api/sals/custs/hp-login-user/${hpLoginUserId}`),
}

export default hpLoginUserService
