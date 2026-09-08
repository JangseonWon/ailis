import { api } from '@/hooks/shared/api/useApi'
import type { AxiosResponse } from 'axios'
import type { TstCategoryDto } from '@/core/dto/tstCate.dto'

type TstCateParams = { largeCateCd?: string; useYn?: boolean }

const tstCateService = {
  getCategories: (params: TstCateParams): Promise<AxiosResponse<TstCategoryDto[]>> =>
    api.get('/api/tst/bbs/tst-cate', params),
}

export default tstCateService
