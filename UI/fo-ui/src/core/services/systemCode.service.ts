import type { SystemCodeMap } from '@/core/dto/systemCode.dto'
import { api } from '@/hooks/shared/api/useApi'
import type { AxiosResponse } from 'axios'

const systemCodeService = {
  getSystemCodesByCates: (
    cateCds: string[]
  ): Promise<AxiosResponse<SystemCodeMap>> =>
    api.get('/api/base/system-codes/by-cates', { cateCds: cateCds.join(',') }),
}

export default systemCodeService
