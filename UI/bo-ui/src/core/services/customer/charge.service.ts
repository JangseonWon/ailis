import {
  ChargeCommand,
  ChargeResponse,
  ChargeSearchParam,
} from '@/core/dto/customer/charge.dto'
import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const chargeService = {
  getChargeList: (
    params: PageParams & ChargeSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<ChargeResponse>>> =>
    api.get('/api/sals/custs/charges/list', params, headerParams),

  getCharge: (
    custChargeId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ChargeResponse>> =>
    api.get(`/api/sals/custs/charges/${custChargeId}`, undefined, headerParams),

  createCharge: (
    command: ChargeCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ChargeResponse>> =>
    api.post('/api/sals/custs/charges', command, headerParams),

  updateCharge: (
    custChargeId: string,
    command: ChargeCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ChargeResponse>> =>
    api.put(`/api/sals/custs/charges/${custChargeId}`, command, headerParams),

  deleteCharge: (
    custChargeId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> =>
    api.remove(`/api/sals/custs/charges/${custChargeId}`, headerParams),
}

export default chargeService
