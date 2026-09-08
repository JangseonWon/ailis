import { HeaderParams, Page } from '@/core/dto/shared/shared.dto'
import {
  UserMenuAuthResponse,
  UserMenuAuthSearchParam,
} from '@/core/dto/user/userMenuAuth.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export const userMenuAuthService = {
  /**
   * 사용자 메뉴 권한 목록 조회
   */
  getUserMenuAuths: async (
    params: UserMenuAuthSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<UserMenuAuthResponse>>> =>
    await api.get('/api/base/users/auth/menus', params, headerParams),
}
