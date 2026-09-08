import { HeaderParams } from '@/core/dto/shared/shared.dto'
import {
  WorkListItemDetailResponse,
  WorkListItemRegisterRequest,
  WorkListItemResponse,
  WorkListItemUpdateRequest,
  WorkListRegisterRequest,
  WorkListResponse,
  WorkListSearchParam,
  WorkListUpdateRequest,
} from '@/core/dto/tst/workList.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const workListService = {
  getWorkLists: (
    params?: WorkListSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<WorkListResponse[]>> =>
    api.get('/api/tst/bbs/wrklist', params, headerParams),

  getWorkListItems: (
    wrklistCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<WorkListItemDetailResponse[]>> =>
    api.get(`/api/tst/bbs/wrklist/${wrklistCd}/items`, {}, headerParams),

  getWorkListItemsByCds: (
    wrklistCds: string[],
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<WorkListItemDetailResponse[]>> =>
    api.get('/api/tst/bbs/wrklist/items', { wrklistCds }, headerParams),

  registerWorkList: (
    data: WorkListRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<WorkListResponse>> =>
    api.post('/api/tst/bbs/wrklist', data, headerParams),

  updateWorkList: (
    params: { wrklistCd: string; data: WorkListUpdateRequest },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<WorkListResponse>> =>
    api.put(`/api/tst/bbs/wrklist/${params.wrklistCd}`, params.data, headerParams),

  registerWorkListItem: (
    data: WorkListItemRegisterRequest,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<WorkListItemResponse>> =>
    api.post('/api/tst/bbs/wrklist/item', data, headerParams),

  updateWorkListItem: (
    params: {
      wrklistItmId: string
      wrklistCd: string
      data: WorkListItemUpdateRequest
    },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<WorkListItemResponse>> =>
    api.put(
      `/api/tst/bbs/wrklist/item/${params.wrklistItmId}`,
      params.data,
      headerParams,
      {
        params: {
          wrklistCd: params.wrklistCd,
        },
      }
    ),

  deleteWorkListItem: (
    params: { wrklistItmId: string; wrklistCd: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.remove(`/api/tst/bbs/wrklist/item/${params.wrklistItmId}`, params, headerParams),
}

export default workListService
