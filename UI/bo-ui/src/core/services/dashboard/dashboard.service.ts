import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const dashboardService = {
  getGuestToken: (params: string): Promise<AxiosResponse<any>> =>
    api.post(`/api/superset/token?dashboardId=${params}`),
}

export default dashboardService
