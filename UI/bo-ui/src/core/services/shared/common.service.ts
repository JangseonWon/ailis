import {
  NotificationRegisterCommand,
  NotificationResponse,
  NotificationSearchParam,
} from '@/core/dto/shared/common.dto'
import { HeaderParams, Page, PageParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const commonService = {
  createNotification: (
    data: NotificationRegisterCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<NotificationResponse>> =>
    api.post(`/api/base/users/ntcn`, data, headerParams),

  getNotifications: (
    params: NotificationSearchParam & PageParams,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Page<NotificationResponse>>> =>
    api.get(`/api/base/users/ntcn`, params, headerParams),

  markAsRead: (
    userNtcnId: number,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<NotificationResponse>> =>
    api.put(`/api/base/users/ntcn/${userNtcnId}`, undefined, headerParams),

  markAllAsRead: (
    params?: undefined,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.put(`/api/base/users/ntcn`, undefined, headerParams),

  getUnreadCount: (
    params?: undefined,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<number>> =>
    api.get(`/api/base/users/ntcn/unread-count`, undefined, headerParams),
}

export default commonService
