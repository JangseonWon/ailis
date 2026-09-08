import { api } from '@/hooks/shared/api/useApi'
import type { HpLoginUserCommand, HpLoginUserResponse } from '@/core/dto/hpLoginUser.dto'
import type { AxiosResponse } from 'axios'

type Page<T> = {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

type PageParams = {
  page: number
  size: number
  loginNm?: string
  loginId?: string
  useYn?: boolean
}

const hpLoginUserService = {
  getHpLoginUserList: (
    params: PageParams
  ): Promise<AxiosResponse<Page<HpLoginUserResponse>>> =>
    api.get('/api/sals/custs/hp-login-user', params),

  createHpLoginUser: (
    command: HpLoginUserCommand
  ): Promise<AxiosResponse<HpLoginUserResponse>> =>
    api.post('/api/sals/custs/hp-login-user', command),

  updateHpLoginUser: (
    hpLoginUserId: string,
    command: HpLoginUserCommand
  ): Promise<AxiosResponse<HpLoginUserResponse>> =>
    api.put(`/api/sals/custs/hp-login-user/${hpLoginUserId}`, command),

  deleteHpLoginUser: (hpLoginUserId: string): Promise<AxiosResponse<void>> =>
    api.remove(`/api/sals/custs/hp-login-user/${hpLoginUserId}`),
}

export default hpLoginUserService
