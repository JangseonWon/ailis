import { api } from '@/hooks/shared/api/useApi'
import type { LoginReqDto, AuthResult, UserInfoDto } from '@/core/dto/auth.dto'
import type { AxiosResponse } from 'axios'

const authService = {
  login: (params: LoginReqDto): Promise<AxiosResponse<AuthResult>> =>
    api.post('/api/auth/login', params),
  me: (): Promise<AxiosResponse<UserInfoDto>> =>
    api.get('/api/auth/account/me'),
  logout: (): Promise<AxiosResponse<void>> =>
    api.post('/api/auth/logout'),
  refreshToken: (): Promise<AxiosResponse<number>> =>
    api.post('/api/auth/token/refresh'),
  getTokenTimeLeft: (): Promise<AxiosResponse<number>> =>
    api.get('/api/auth/token/timeleft'),
}

export default authService
