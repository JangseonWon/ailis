import { HeaderParams } from '@/core/dto/shared/shared.dto'
import {
  SpecimenRegisterCommand,
  SpecimenResponse,
  SpecimenSearchParam,
  SpecimenUpdateCommand,
} from '@/core/dto/tst/specimen.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const specimenService = {
  // 검체 목록 조회 (검색 포함)
  getSpecimens: (
    params?: SpecimenSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SpecimenResponse[]>> =>
    api.get('/api/tst/bbs/spcm', params, headerParams),

  // 검체 단건 조회
  getSpecimen: (
    spcmCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SpecimenResponse>> =>
    api.get(`/api/tst/bbs/spcm/${spcmCd}`, {}, headerParams),

  // 검체 등록
  registerSpecimen: (
    data: SpecimenRegisterCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SpecimenResponse>> =>
    api.post('/api/tst/bbs/spcm', data, headerParams),

  // 검체 수정
  updateSpecimen: (
    params: { spcmCd: string; data: SpecimenUpdateCommand },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<SpecimenResponse>> =>
    api.put(`/api/tst/bbs/spcm/${params.spcmCd}`, params.data, headerParams),

  // 검체 삭제 (soft delete)
  deleteSpecimen: (
    spcmCd: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.remove(`/api/tst/bbs/spcm/${spcmCd}`, {}, headerParams),
}

export default specimenService
