import {
  ExrtCommand,
  ExrtListResponse,
  ExrtResponse,
  ExrtSearchParam,
  ExrtUpdateCommand,
} from '@/core/dto/customer/exrt.dto'
import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const exrtService = {
  // 환율 목록 조회 (Page 기반)
  getExrtList: (
    params: ExrtSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<ExrtListResponse>>> =>
    api.get('/api/sals/custs/exrt', params, headerParams),

  getExrtsBy: (
    params: { stndDt: string; crcyCd: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExrtResponse[]>> => {
    return api.get('/api/sals/custs/exrt', params, headerParams)
  },

  // 환율 상세 조회
  getExrtDetail: (
    exrtId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExrtResponse>> =>
    api.get(`/api/sals/custs/exrt/${exrtId}`, undefined, headerParams),

  // 환율 생성
  createExrt: (
    command: ExrtCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExrtResponse>> =>
    api.post('/api/sals/custs/exrt', command, headerParams),

  // 환율 수정 (기준환율만)
  updateExrt: (
    exrtId: number,
    command: ExrtUpdateCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ExrtResponse>> =>
    api.put(`/api/sals/custs/exrt/${exrtId}`, command, headerParams),

  // 환율 삭제
  deleteExrt: (
    exrtId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.remove(`/api/sals/custs/exrt/${exrtId}`, undefined, headerParams),
}

export default exrtService
