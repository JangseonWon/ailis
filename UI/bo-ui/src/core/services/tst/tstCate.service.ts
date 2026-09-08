import { HeaderParams } from '@/core/dto/shared/shared.dto'
import {
  MediumCateCdResDto,
  TestCategoryUpdateReqDto,
  TstCategoryRegisterReqDto,
} from '@/core/dto/tst/tstCate.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const tstCateService = {
  //중분류 코드 조회
  getCategoriesByLargeCategory: (
    params?: { largeCateCd?: string; useYn?: boolean },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<MediumCateCdResDto[]>> => {
    return api.get(`/api/tst/bbs/tst-cate`, params, headerParams)
  },
  registerCategory: (
    body?: TstCategoryRegisterReqDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> => {
    return api.post(`/api/tst/bbs/tst-cate`, body, headerParams)
  },
  updateCategory: (
    cateId: string,
    data: TestCategoryUpdateReqDto,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> => {
    return api.put(`/api/tst/bbs/tst-cate/${cateId}`, data, headerParams)
  },
  deleteCategory: (
    cateId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> => {
    return api.remove(`/api/tst/bbs/tst-cate/${cateId}`, headerParams)
  },
}

export default tstCateService
