import { api } from '@/hooks/shared/api/useApi'
import type { HospitalCommand, HospitalResponse } from '@/core/dto/hospital.dto'
import type { AxiosResponse } from 'axios'

const hospitalService = {
  getList: (): Promise<AxiosResponse<HospitalResponse[]>> => api.get('/api/sals/hospitals'),

  create: (body: HospitalCommand): Promise<AxiosResponse<HospitalResponse>> =>
    api.post('/api/sals/hospitals', body),

  update: (custMstId: string, body: HospitalCommand): Promise<AxiosResponse<HospitalResponse>> =>
    api.patch(`/api/sals/hospitals/${custMstId}`, body),
}

export default hospitalService
