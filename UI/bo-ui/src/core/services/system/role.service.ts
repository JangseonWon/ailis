import { HeaderParams } from '@/core/dto/shared/shared.dto'
import { RoleRegisterCommand, RoleResponse } from '@/core/dto/system/role.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

export const roleService = {
  getRoles: async (
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<RoleResponse[]>> =>
    await api.get(`/api/base/roles`, {}, headerParams),

  registerRole: async (
    data: RoleRegisterCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<RoleResponse>> =>
    await api.post(`/api/base/roles`, data, headerParams),
}
