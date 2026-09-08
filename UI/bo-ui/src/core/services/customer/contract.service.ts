import {
  ContractCommand,
  ContractResponse,
} from '@/core/dto/customer/contract.dto'
import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const contractService = {
  getContractList: (
    custMstId: string,
    params: PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<ContractResponse>>> =>
    api.get(
      `/api/sals/custs/cntrs?custMstId=${custMstId}`,
      params,
      headerParams
    ),

  getContractDetail: (
    custCntrId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ContractResponse>> =>
    api.get(`/api/sals/custs/cntrs/${custCntrId}`, undefined, headerParams),

  createContract: (
    custMstId: string,
    command: ContractCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ContractResponse>> =>
    api.post(
      `/api/sals/custs/cntrs?custMstId=${custMstId}`,
      command,
      headerParams
    ),

  updateContract: (
    custMstId: string,
    custCntrId: number,
    command: ContractCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ContractResponse>> =>
    api.put(
      `/api/sals/custs/cntrs/${custCntrId}?custMstId=${custMstId}`,
      command,
      headerParams
    ),

  deleteContract: (
    custMstId: string,
    custCntrId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> =>
    api.remove(
      `/api/sals/custs/cntrs/${custCntrId}?custMstId=${custMstId}`,
      headerParams
    ),
}

export default contractService
