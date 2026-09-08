import { Page } from '@/core/dto/shared/shared.dto'
import {
  CustItemSalesResponse,
  CustItemSalesSearchParam,
} from '@/core/dto/tst/custItemSales.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const custItemSalesService = {
  /**
   * 거래처별 품목별 매출 페이징 조회 (POST: 동적 필터 구조체 전달)
   * ApiDataTable이 page/size/sort를 params 객체에 병합하여 호출
   */
  searchCustItemSales: (
    params: CustItemSalesSearchParam & {
      page?: number
      size?: number
      sort?: string
    }
  ): Promise<AxiosResponse<Page<CustItemSalesResponse>>> => {
    const { page, size, sort, ...body } = params
    return api.post('/api/req/cust-item-sales/search', body, undefined, {
      params: { page, size, sort },
    })
  },

  /**
   * 거래처별 품목별 매출 엑셀 다운로드
   */
  downloadExcel: (
    body: CustItemSalesSearchParam
  ): Promise<AxiosResponse<Blob>> =>
    api.post('/api/req/cust-item-sales/excel', body, undefined, {
      responseType: 'blob',
    }),
}

export default custItemSalesService
