import { api } from '@/hooks/shared/api/useApi'
import { useAuthStore } from '@/store/useAuthStore'
import type { PageParams } from '@/core/dto/shared.dto'
import type {
  TestItemFoDetailDto,
  TestItemRefSimpleDto,
  TestItemSimpleResponse,
  TestItemSpecimenSimpleDto,
} from '@/core/dto/testItem.dto'
import type { AxiosResponse } from 'axios'

type TestItemListParams = PageParams & {
  tstLargeCateCd?: string
  tstMediumCateCd?: string
  keyword?: string
  useYn?: boolean
}

const getLang = () => sessionStorage.getItem('fo-lang') ?? 'ko'

const getFrgnAcctYn = (): string => (useAuthStore.getState().user?.frgnAcctYn ?? false).toString()

const testItemService = {
  getSimpleList: (params: TestItemListParams): Promise<AxiosResponse<TestItemSimpleResponse>> =>
    api.get('/api/tst/bts/item/base/simple', params, {
      'fo-lang': getLang(),
      'X-Frgn-Acct-Yn': getFrgnAcctYn(),
    }),
  getLabsSimpleList: (params: TestItemListParams): Promise<AxiosResponse<TestItemSimpleResponse>> =>
    api.get('/api/tst/bts/item/base/labs-simple', params, {
      'fo-lang': getLang(),
    }),
  getCustPossSimpleList: (
    params: TestItemListParams,
  ): Promise<AxiosResponse<TestItemSimpleResponse>> =>
    api.get('/api/tst/bts/item/base/cust-poss-simple', params, {
      'fo-lang': getLang(),
      'X-Frgn-Acct-Yn': getFrgnAcctYn(),
    }),
  getSpecimens: (tstCd: string): Promise<AxiosResponse<TestItemSpecimenSimpleDto[]>> =>
    api.get(`/api/tst/bts/item/base/${tstCd}/specimens`),
  getRefItems: (tstCd: string): Promise<AxiosResponse<TestItemRefSimpleDto[]>> =>
    api.get(`/api/tst/bts/item/base/${tstCd}/ref-items`, undefined, { 'fo-lang': getLang() }),
  getDetail: (tstCd: string, lang: string): Promise<AxiosResponse<TestItemFoDetailDto>> =>
    api.get(`/api/tst/bts/item/base/${tstCd}/fo-detail`, undefined, { 'fo-lang': lang }),
}

export default testItemService
