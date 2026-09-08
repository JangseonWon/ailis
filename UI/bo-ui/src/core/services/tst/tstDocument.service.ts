import { AxiosResponse } from 'axios'
import { api } from '@hooks/shared/api/useApi'
import {
  TstDocListResponse,
  TstDocSearchParam,
} from '@/core/dto/tst/tstDocument.dto'

/**
 * 검사의뢰 제출서류(의뢰서/동의서) 조회 서비스.
 *
 * 파일 실물은 LIMS 의 S3 에만 있고 그 엔드포인트는 내부망이다.
 * 브라우저가 직접 붙을 수 없어 req-service 가 프록시한다.
 *
 * 등록/삭제 API 는 두지 않는다. 화면에서 파일 CUD 를 하지 않기 때문이다.
 * (매핑은 LIMS 가 ex-gateway 를 통해 직접 등록한다)
 */
const tstDocumentService = {
  /**
   * 의뢰별 서류 목록.
   *
   * tstCd 를 주면 의뢰 단위 서류 + 해당 검사코드 서류만 내려온다.
   */
  getTstDocuments: (
    params: TstDocSearchParam
  ): Promise<AxiosResponse<TstDocListResponse>> =>
    api.get('/api/req/rbs/tst-documents', params),

  /**
   * 뷰어용 이미지.
   *
   * 원본은 PDF 이지만 내용이 스캔 이미지 1장이라 서버가 이미지를 추출해 내려준다.
   * blob 으로 받아 createObjectURL 로 표시한다. `<img src>` 에 API URL 을 직접 넣지 않는 이유는
   * 게이트웨이가 다른 오리진이고 인증 쿠키를 실어야 하기 때문이다.
   */
  getTstDocumentImage: (tstDocId: string): Promise<AxiosResponse<Blob>> =>
    api.get(
      `/api/req/rbs/tst-documents/${tstDocId}/image`,
      undefined,
      undefined,
      { responseType: 'blob' }
    ),

  /** 원본 파일 다운로드. 이미지 추출이 실패하는 문서의 폴백 경로로도 쓴다. */
  downloadTstDocument: (tstDocId: string): Promise<AxiosResponse<Blob>> =>
    api.get(
      `/api/req/rbs/tst-documents/${tstDocId}/download`,
      undefined,
      undefined,
      { responseType: 'blob' }
    ),
}

export default tstDocumentService
