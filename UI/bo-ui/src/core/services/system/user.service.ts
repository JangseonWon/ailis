import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import {
  UserRegisterCommand,
  UserResponse,
  UserSearchParam,
  UserUpdateCommand,
} from '@/core/dto/system/user.dto'
import { SearchType } from '@/core/enums/system/user.enums'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const userService = {
  getUserList: (
    params: UserSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<UserResponse>>> => {
    const { searchType, keyword, ...restParams } = params
    const queryParams: Partial<UserSearchParam & PageParams> = { ...restParams }

    if (keyword) {
      switch (searchType) {
        case SearchType.USER_NAME:
          queryParams.userNm = keyword
          break
        case SearchType.EMAIL:
          queryParams.emailAddr = keyword
          break
        case SearchType.DEPT_CODE:
          queryParams.deptCd = keyword
          break
        case SearchType.ALL:
        default:
          queryParams.q = keyword
          break
      }
    }

    return api.get(`/api/base/users`, queryParams, headerParams)
  },

  getUser: (
    userId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<UserResponse>> =>
    api.get(`/api/base/users/${userId}`, undefined, headerParams),

  createUser: (
    command: UserRegisterCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<UserResponse>> =>
    api.post(`/api/base/users`, command, headerParams),

  updateUser: (
    userId: string,
    command: UserUpdateCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<UserResponse>> =>
    api.put(`/api/base/users/${userId}`, command, headerParams),

  resetPassword: (
      userId: string,
      headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
      api.post(`/api/base/users/${userId}/reset-password`, null, headerParams),

  searchUsers: (
    params: UserSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<UserResponse[]>> =>
    api.get(`/api/base/users/search`, params, headerParams),
}

export default userService
