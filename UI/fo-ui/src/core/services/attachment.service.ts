import { api } from '@/hooks/shared/api/useApi'
import type { AxiosResponse } from 'axios'
import type { AttachedFileDto } from '@/core/dto/attachment.dto'

const attachmentService = {
  getByGroupId: (groupId: string): Promise<AxiosResponse<AttachedFileDto[]>> =>
    api.get(`/api/base/attachements/by-groupid/${groupId}`),
  // 화면에 인라인으로 띄우는 용도(Content-Disposition: inline, 실제 이미지 Content-Type). 다운로드(강제 첨부) 용도인
  // downloadFile과 달리 이걸 써야 <img>/Blob이 올바른 MIME 타입으로 렌더링된다.
  getImage: (id: string): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/base/attachements/image/${id}`, undefined, undefined, { responseType: 'blob' }),
  downloadFile: (id: string): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/base/attachements/download/${id}`, undefined, undefined, { responseType: 'blob' }),
  downloadByGroupId: (groupId: string): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/base/attachements/download/group/${groupId}`, undefined, undefined, { responseType: 'blob' }),
  downloadZipByGroupId: (groupId: string): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/base/attachements/download/group/${groupId}/zip`, undefined, undefined, { responseType: 'blob' }),
}

export default attachmentService
