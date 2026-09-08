import { AttachedFileType } from '@/core/dto/shared/attachFile.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import { useCallback } from 'react'

export const useFileUpload = () => {
  // 파일 업로드 함수
  const fileUpload = useCallback(
    async (uploadFile: File, fileType: AttachedFileType) => {
      return await attachFileService.uploadFile({
        file: uploadFile,
        fileType: fileType,
      })
    },
    []
  )

  // 첨부파일 디비에 저장하는 함수
  const saveAttachedFile = useCallback(
    async (
      uploadFile: File,
      realFileName: string,
      fileType: string,
      fileId: string,
      filepath: string,
      fileExtension?: string
    ) => {
      return await attachFileService.saveAttachedFiles({
        attachedFileGroupId: fileId || null,
        newFiles: [
          {
            uploadType: fileType,
            filePath: filepath,
            orgFileName: uploadFile.name,
            realFileName: realFileName,
            fileSize: uploadFile.size,
            mimeType: uploadFile.type,
            useYn: true,
            fileExtension: fileExtension || 'jpg',
          },
        ],
      })
    },
    []
  )

  return {
    fileUpload,
    saveAttachedFile,
  }
}
