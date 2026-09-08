import {
  SalsActionCommand,
  SalsActionResponse,
  SalsActionSearchParam,
} from '@/core/dto/customer/salsAction.dto';
import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto';
import { api } from '@hooks/shared/api/useApi';
import { AxiosResponse } from 'axios';

const salsActionService = {
  getSalsActions: (
    custMstId: string,
    params: PageParams & SalsActionSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<SalsActionResponse>>> =>
    api.get(
      `/api/sals/custs/actions?custMstId=${custMstId}`,
      params,
      headerParams
    ),

  getSalsActionDetail: (
    salsActionId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SalsActionResponse>> =>
    api.get(`/api/sals/custs/actions/${salsActionId}`, undefined, headerParams),

  createSalsAction: (
    command: SalsActionCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SalsActionResponse>> =>
    api.post(`/api/sals/custs/actions`, command, headerParams),

  deleteSalsAction: (
    salsActionId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> =>
    api.remove(`/api/sals/custs/actions/${salsActionId}`, headerParams),

  updateSalsAction: (
    salsActionId: number,
    command: SalsActionCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SalsActionResponse>> =>
    api.put(`/api/sals/custs/actions/${salsActionId}`, command, headerParams),
};

export default salsActionService;
