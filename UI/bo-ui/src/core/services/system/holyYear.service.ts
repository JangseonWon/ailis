import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const holyYearService = {
  getHolyYears: (
    params: HolyYearSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<HolyYearResponse[]>> =>
    api.get('/api/base/holy-year', params, headerParams),

  getHolyYearPage: (
    params: HolyYearSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<HolyYearResponse>>> =>
    api.get('/api/base/holy-year/page', params, headerParams),

  register: (
    data: HolyYearRegisterCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<HolyYearResponse>> =>
    api.post('/api/base/holy-year', data, headerParams),

  update: (
    holyId: number,
    data: HolyYearUpdateCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<HolyYearResponse>> =>
    api.put(`/api/base/holy-year/${holyId}`, data, headerParams),

  delete: (
    holyId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.remove(`/api/base/holy-year/${holyId}`, undefined, headerParams),

  importHolidays: (
    data: HolyYearImportCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<HolyYearImportResponse>> =>
    api.post('/api/base/holy-year/import', data, headerParams),
}

export default holyYearService
