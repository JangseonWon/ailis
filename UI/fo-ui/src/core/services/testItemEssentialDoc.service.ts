import { api } from '@/hooks/shared/api/useApi'
import type { AxiosResponse } from 'axios'
import type { TestItemEssentialDocDto } from '@/core/dto/testItemEssentialDoc.dto'

const testItemEssentialDocService = {
  getByTestCd: (tstCd: string): Promise<AxiosResponse<TestItemEssentialDocDto[]>> =>
    api.get(`/api/tst/bts/item/base/${tstCd}/fo-essential-docs`),
}

export default testItemEssentialDocService
