import { HeaderParams } from '@/core/dto/shared/shared.dto'
import {
  TabTestChargeDtoReq,
  TabTestChargeDtoRes,
} from '@/core/dto/tst/tabTestCharge.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const tabTestChargeService = {
  // 검사종목 기준수가 목록 조회
  getChargesByTest: (
    params: {
      tstCd?: string
    },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<TabTestChargeDtoRes[]>> => {
    return api.get(`/api/tst/bts/item/stnd-charge`, params, headerParams)
  },

  // 검사종목 기준수가 등록
  registerCharge: (
    params: TabTestChargeDtoReq
  ): Promise<AxiosResponse<void>> => {
    return api.post(`/api/tst/bts/item/stnd-charge`, params)
  },

  updateCharge: (params: {
    stndChargeId: string
    req: TabTestChargeDtoReq
  }): Promise<AxiosResponse<void>> => {
    return api.put(
      `/api/tst/bts/item/stnd-charge/${params.stndChargeId}`,
      params.req
    )
  },

  getCharge: (
    stndChargeId: string
  ): Promise<AxiosResponse<TabTestChargeDtoRes>> => {
    return api.get(`/api/tst/bts/item/stnd-charge/${stndChargeId}`)
  },
}

export default tabTestChargeService
