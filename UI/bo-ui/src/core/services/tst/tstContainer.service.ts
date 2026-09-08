import { AxiosResponse } from 'axios'
import { api } from '@hooks/shared/api/useApi'
import { SpecimenContainerDto } from '@/core/dto/tst/tstContainer.dto'
import { HeaderParams } from '@/core/dto/shared/shared.dto'

const tstContainerService = {
  /** 목록 조회 */
  getContainers: (
      params: { cntnNm?: string },
      headerParams?: HeaderParams
  ): Promise<AxiosResponse<SpecimenContainerDto[]>> => {
    return api.get(`/api/tst/bbs/spcm-cntn`, params, headerParams)
  },

  /** 디테일 조회 */
  getContainerDetail: (
      spcmCntnCd: string,
      headerParams?: HeaderParams
  ): Promise<AxiosResponse<SpecimenContainerDto>> => {
    return api.get(`/api/tst/bbs/spcm-cntn/${spcmCntnCd}`, {}, headerParams)
  },

  /** 등록 */
  registerContainer: (
      request: SpecimenContainerDto,
      headerParams?: HeaderParams
  ): Promise<AxiosResponse<SpecimenContainerDto>> => {
    return api.post(`/api/tst/bbs/spcm-cntn`, request, headerParams)
  },

  /** 수정 */
  updateContainer: (
      request: SpecimenContainerDto,
      headerParams?: HeaderParams,
  ): Promise<AxiosResponse<SpecimenContainerDto>> => {
    return api.put(`/api/tst/bbs/spcm-cntn/${request.spcmCntnCd}`, request, headerParams)
  },

  /** 삭제 */
  deleteContainer: (
      spcmCntnCd: string,
      headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> => {
    return api.remove(`/api/tst/bbs/spcm-cntn/${spcmCntnCd}`, headerParams)
  }
}

export default tstContainerService
