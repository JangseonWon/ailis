import { api } from '@/hooks/shared/api/useApi'
import i18n from '@/i18n'
import { useAuthStore } from '@/store/useAuthStore'
import type { NoticeSearchParam, Notice, NoticePage, NoticeSummary, AttachedFileItem } from '@/core/dto/notice.dto'
import type { HeaderParams } from '@/core/dto/shared.dto'
import type { AxiosResponse } from 'axios'

/**
 * 로그인 상태면 게이트웨이가 거래처 실제 국가값으로 X-Auth-FrgnAcctYn을 채워 넣으므로 헤더를 보내지 않는다.
 * 비로그인 상태면 거래처 정보가 없으므로 브라우저 언어로 국내/해외를 대체 판단해 직접 헤더를 실어 보낸다.
 */
const anonFrgnAcctYnHeader = (): HeaderParams | undefined => {
  if (useAuthStore.getState().isLogin) return undefined
  return { 'X-Auth-FrgnAcctYn': String(i18n.language !== 'ko') }
}

const noticeService = {
  getNotices: (params: NoticeSearchParam): Promise<AxiosResponse<NoticePage>> =>
    api.get('/api/base/fo/notifications', params, anonFrgnAcctYnHeader()),
  getPopupNotices: (): Promise<AxiosResponse<Notice[]>> =>
    api.get('/api/base/fo/notifications/popups', undefined, anonFrgnAcctYnHeader()),
  getNotice: (notiId: number): Promise<AxiosResponse<Notice>> =>
    api.get(`/api/base/fo/notifications/${notiId}`, undefined, anonFrgnAcctYnHeader()),
  getPrevNotice: (notiId: number): Promise<AxiosResponse<NoticeSummary | null>> =>
    api.get(`/api/base/fo/notifications/${notiId}/prev`, undefined, anonFrgnAcctYnHeader()),
  getNextNotice: (notiId: number): Promise<AxiosResponse<NoticeSummary | null>> =>
    api.get(`/api/base/fo/notifications/${notiId}/next`, undefined, anonFrgnAcctYnHeader()),
  getAttachmentsByGroupId: (groupId: string): Promise<AxiosResponse<AttachedFileItem[]>> =>
    api.get(`/api/base/attachements/by-groupid/${groupId}`),
  downloadAttachment: (attachedFileId: string): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/base/attachements/download/${attachedFileId}`, undefined, undefined, { responseType: 'blob' }),
}

export default noticeService
