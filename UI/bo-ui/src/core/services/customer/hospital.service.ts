import {api} from '@hooks/shared/api/useApi'
import {AxiosResponse} from 'axios'
import {
  HospitalDetailResponse,
  HospitalDeviceResponse,
  HospitalMediSbjtResponse
} from "@/core/dto/customer/hospital.dto";

const hospitalService = {
    getHospitalDetail: (
    careInstId: string,
  ): Promise<AxiosResponse<HospitalDetailResponse>> =>
    api.get(`/api/sals/custs/hosp-mst/${careInstId}`),

    getHospitalMediSbjt: (
      careInstId: string,
  ): Promise<AxiosResponse<HospitalMediSbjtResponse>> =>
      api.get(`/api/sals/custs/hosp-medi-sbjt/${careInstId}`),

    getHospitalDevice: (
      careInstId: string,
  ): Promise<AxiosResponse<HospitalDeviceResponse>> =>
      api.get(`/api/sals/custs/hosp-device/${careInstId}`),
}

export default hospitalService
