import { HeaderParams } from '@/core/dto/shared/shared.dto'
import {
  ChargeChangeApprovalResponse,
  ChargeChangeApprovalSearchParam,
} from '@/core/dto/statistics/chargeChangeApproval.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const chargeChangeApprovalService = {
  // 수가변경 승인처리 목록 조회 (시검취소, 미완료승인대기 제외)
  // GET /api/stat/charge-change-approval
  // rbs_tst_item WHERE charge_change_cd IS NOT NULL AND closing_cd = 'CLCD_Y'
  getChargeChangeApprovals: (
    params?: ChargeChangeApprovalSearchParam,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<ChargeChangeApprovalResponse[]>> => {
    return api.get(`/api/tst/stat/charge-change-approval`, params, headerParams)
  },
}

export default chargeChangeApprovalService
