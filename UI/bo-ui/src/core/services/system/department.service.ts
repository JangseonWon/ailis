import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import {
  DepartmentDetailResponse,
  DepartmentListResponse,
  DepartmentListSimpleResponse,
  DepartmentRegisterCommand,
  DepartmentSearchParam,
  DepartmentSimpleSearchParam,
  DepartmentTreeNode,
  DepartmentUpdateCommand,
  DepartmentUserParam,
} from '@/core/dto/system/department.dto'
import { UserResponse, UserSearchParam } from '@/core/dto/system/user.dto'
import { DeptAutoComplete } from '@/core/dto/tst/testResult.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const departmentService = {
  getDepartmentTree: (
    params?: undefined,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DepartmentTreeNode[]>> =>
    api.get(`/api/base/departments`, undefined, headerParams),

  searchDepartments: (
    params: DepartmentSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DepartmentListResponse[]>> =>
    api.get(`/api/base/departments/search`, params, headerParams),

  getDepartmentDetail: (
    departmentId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DepartmentDetailResponse>> =>
    api.get(`/api/base/departments/${departmentId}`, undefined, headerParams),

  getUsersByDepartmentId: (
    params: DepartmentUserParam & UserSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<UserResponse>>> => {
    const { departmentId, ...queryParams } = params
    return api.get(
      `/api/base/departments/${departmentId}/users`,
      queryParams,
      headerParams
    )
  },

  registerDepartment: (
    data: DepartmentRegisterCommand,
    headerParams?: HeaderParams
  ) => api.post(`/api/base/departments`, data, headerParams),

  updateDepartment: (
    departmentId: string,
    data: DepartmentUpdateCommand,
    headerParams?: HeaderParams
  ) => api.put(`/api/base/departments/${departmentId}`, data, headerParams),

  getSimpleDepartments: (
    params: DepartmentSimpleSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<DepartmentListSimpleResponse[]>> =>
    api.get(`/api/base/departments/simple-list`, params, headerParams),

  /**
   * 부서 자동완성
   */
  getDeptAutoComplete: (params: {
    keyword: string
  }): Promise<AxiosResponse<DeptAutoComplete[]>> =>
    api.get(`/api/base/departments/autocomplete`, params),
}

export default departmentService
