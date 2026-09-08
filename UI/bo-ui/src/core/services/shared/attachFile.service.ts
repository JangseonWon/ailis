import {
  AttachedFile,
  AttachedFileGroupCreateCommand,
  AttachedFileResponse,
  UploadFileCommand,
} from '@/core/dto/shared/attachFile.dto'
import { HeaderParams } from '@/core/dto/shared/shared.dto'
import { api } from '@hooks/shared/api/useApi'
import { AxiosResponse } from 'axios'

const attachFileService = {
  /**
   * 파일 업로드 (multipart/form-data)
   */
  uploadFile: (
    params: UploadFileCommand & { tstCd?: string },
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<any>> => {
    const query = params.tstCd
      ? `?tst_cd=${encodeURIComponent(params.tstCd)}`
      : ''
    return api.post(
      `/api/base/attachements/upload/${params.fileType}${query}`,
      { file: params.file },
      headerParams,
      {
        headers: { 'Content-Type': 'multipart/form-data' },
      }
    )
  },

  /**
   * 첨부파일 정보 저장
   * @param command - 첨부파일 그룹 생성 커맨드 (attachedFileGroupId + newFiles)
   */
  saveAttachedFiles: (
    command: AttachedFileGroupCreateCommand,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<AttachedFileResponse>> =>
    api.post(`/api/base/attachements`, command, headerParams),

  /**
   * 첨부파일 상세 조회
   */
  getAttachedFile: (
    id: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<AttachedFile>> =>
    api.get(`/api/base/attachements/${id}`, undefined, headerParams),

  /**
   * IDs로 첨부파일 목록 조회
   */
  getAttachedFileListByIds: (
    ids: string[],
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<AttachedFile[]>> =>
    api.get(
      `/api/base/attachements/byids?ids=${ids.join(',')}`,
      undefined,
      headerParams
    ),

  /**
   * 첨부파일 그룹 ID로 파일 목록 조회
   */
  getFilesByGroupId: (
    groupId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<AttachedFile[]>> =>
    api.get(
      `/api/base/attachements/by-groupid/${groupId}`,
      undefined,
      headerParams
    ),

  /**
   * 이미지 다운로드
   */
  downloadImage: (
    id: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/base/attachements/image/${id}`, undefined, headerParams, {
      responseType: 'blob',
    }),

  /**
   * 파일 다운로드
   */
  downloadFile: (
    id: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Blob>> =>
    api.get(`/api/base/attachements/download/${id}`, undefined, headerParams, {
      responseType: 'blob',
    }),

  /**
   * 그룹 ID로 파일 다운로드 (그룹 내 최신 파일 1개)
   */
  downloadFileByGroupId: (
    groupId: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<Blob>> =>
    api.get(
      `/api/base/attachements/download/group/${groupId}`,
      undefined,
      headerParams,
      {
        responseType: 'blob',
      }
    ),

  /**
   * 첨부파일 삭제
   */
  deleteAttachedFile: (
    id: string,
    headerParams?: HeaderParams
  ): Promise<AxiosResponse<void>> =>
    api.remove(`/api/base/attachements/${id}`, headerParams),
}

export default attachFileService
