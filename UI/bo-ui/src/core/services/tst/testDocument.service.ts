import {
  TestDocumentReq,
  TestDocumentRes,
} from '@/core/dto/tst/testDocument.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const testDocumentService = {
  // 검사의뢰 서류 목록 조회
  getTestDocumnets: (params?: {
    docDivCd?: string
    keyword?: string
  }): Promise<AxiosResponse<TestDocumentRes[]>> =>
    api.get(`/api/tst/bbs/req-doc`, params),

  // 검사의뢰 서류 상세 조회
  getTestDocumentDetail: (
    docCd: string
  ): Promise<AxiosResponse<TestDocumentRes>> =>
    api.get(`/api/tst/bbs/req-doc/${docCd}`),

  // 검사의뢰 서류 등록
  registerTestDocument: (
    params: TestDocumentReq
  ): Promise<AxiosResponse<void>> => api.post(`/api/tst/bbs/req-doc`, params),

  // 검사의뢰 서류 수정
  updateTestDocument: (params: TestDocumentReq): Promise<AxiosResponse<void>> =>
    api.put(`/api/tst/bbs/req-doc/${params.docCd}`, params),

  // 검사의뢰 서류 삭제
  deleteTestDocument: (docCd: string): Promise<AxiosResponse<void>> =>
    api.remove(`/api/tst/bbs/req-doc/${docCd}`),
}

export default testDocumentService
