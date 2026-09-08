import {
  AdminInfoDto,
  AdminLoginReqDto,
  AuthResult,
} from '@/core/dto/shared/auth.dto'
import { HeaderParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const authService = {
  login: (params: AdminLoginReqDto): Promise<AxiosResponse<AuthResult>> =>
    api.post('/api/auth/adminLogin', params),

  logout: (): Promise<AxiosResponse> => api.post('/api/auth/logout'),

  refreshToken: (): Promise<AxiosResponse> =>
    api.post('/api/auth/token/refresh'),

  getTokenTimeLeft: (): Promise<AxiosResponse> =>
    api.get('/api/auth/token/timeleft'),

  accountMe: (
    _: void,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<AdminInfoDto>> =>
    api.get('/api/auth/account/me', _, headerParams),
}

export default authService
