import {
  BarcodeCountResponse,
  BarcodeRequest,
  BarcodeResponse,
  DailyBarcodeRequest,
} from '@/core/dto/tst/barcode.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const barcodeService = {
  generateBarcodes: (
    body: BarcodeRequest
  ): Promise<AxiosResponse<BarcodeResponse>> => {
    return api.post('/api/req/rbs/barcodes', body)
  },

  getDailyCount: (
    tstReqDt: string,
    startTstReqNo?: number | null,
    endTstReqNo?: number | null
  ): Promise<AxiosResponse<BarcodeCountResponse>> => {
    return api.get('/api/req/rbs/barcodes/daily/count', {
      tstReqDt,
      ...(startTstReqNo != null && { startTstReqNo }),
      ...(endTstReqNo != null && { endTstReqNo }),
    })
  },

  generateDaily: (
    body: DailyBarcodeRequest
  ): Promise<AxiosResponse<BarcodeResponse>> => {
    return api.post('/api/req/rbs/barcodes/daily', body)
  },
}

export default barcodeService
