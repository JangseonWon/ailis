import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import {
  DepartmentDetailResponse,
  DepartmentListResponse,
  DepartmentRegisterCommand,
  DepartmentSearchParam,
  DepartmentTreeNode,
  DepartmentUpdateCommand,
  DepartmentUserParam,
} from '@/core/dto/system/department.dto'
import { UserResponse } from '@/core/dto/system/user.dto'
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
    params: DepartmentUserParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<UserResponse>>> =>
    api.get(
      `/api/base/departments/${params.departmentId}/users`,
      { page: params.page, size: params.size },
      headerParams
    ),

  registerDepartment: (
    data: DepartmentRegisterCommand,
    headerParams?: HeaderParams
  ) => api.post(`/api/base/departments`, data, headerParams),

  updateDepartment: (
    departmentId: string,
    data: DepartmentUpdateCommand,
    headerParams?: HeaderParams
  ) => api.put(`/api/base/departments/${departmentId}`, data, headerParams),
}

export default departmentService
