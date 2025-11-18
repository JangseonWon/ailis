import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'
import { Page } from '@/core/dto/shared/shared.dto'
import {
  NoticeDetailResponse,
  NoticeRegisterCommand,
  NoticeResponse,
  NoticeSearchParam,
  NoticeUpdateCommand,
} from '@/core/dto/system/notice.dto'

const noticeService = {
  /**
   * 공지사항 목록 조회
   */
  getNotices: (
    params: NoticeSearchParam,
  ): Promise<AxiosResponse<Page<NoticeResponse>>> =>
    api.get('/api/base/notifications', params),

  /**
   * 공지사항 상세 조회
   */
  getNoticeDetail: (
    notiId: number,
  ): Promise<AxiosResponse<NoticeDetailResponse>> =>
    api.get(`/api/base/notifications/${notiId}`),

  /**
   * 공지사항 등록
   */
  registerNotice: (
    data: NoticeRegisterCommand,
  ): Promise<AxiosResponse<NoticeDetailResponse>> =>
    api.post('/api/base/notifications', data),

  /**
   * 공지사항 수정
   */
  updateNotice: (
    notiId: number,
    data: NoticeUpdateCommand,
  ): Promise<AxiosResponse<NoticeDetailResponse>> =>
    api.put(`/api/base/notifications/${notiId}`, data),

  /**
   * 공지사항 삭제
   */
  deleteNotice: (notiId: number): Promise<AxiosResponse<void>> =>
    api.remove(`/api/base/notifications/${notiId}`),
}

export default noticeService
