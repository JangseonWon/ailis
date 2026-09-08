import {
  AttachedFile,
  AttachedFileType,
} from '@/core/dto/shared/attachFile.dto'
import { FileExtension } from '@/core/dto/shared/shared.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import { useCallback, useState } from 'react'

interface UseFileGroupOptions {
  maxSize?: number
  allowedExtensions?: FileExtension[]
}

interface FileItem {
  isExisting: boolean
  isDeleted?: boolean
  tempAttachedFile: {
    attachedFileId?: string
    orgFileName: string
    file?: File
  }
}

/**
 * 파일 그룹 상태 관리 훅
 * - 기존 파일 / 신규 파일 상태 관리
 * - fileInput 내의 상세 함수 구현
 */
export const useFileInput = ({
  maxSize,
  allowedExtensions,
}: UseFileGroupOptions) => {
  const [files, setFiles] = useState<FileItem[]>([])

  // 파일 크기, 형식 검증
  const validateFile = (file: File): string | null => {
    if (maxSize && file.size > maxSize * 1024 * 1024) {
      return `파일 크기는 ${maxSize}MB 이하만 가능합니다.`
    }
    if (allowedExtensions?.length) {
      const ext = file.name.split('.').pop()?.toLowerCase()
      if (!ext || !allowedExtensions.includes(ext as FileExtension)) {
        return `허용되지 않은 파일 형식입니다.`
      }
    }
    return null
  }

  // 파일 저장 (기존 파일 대체하는 신규 파일 하나만 허용)
  const addFile = useCallback((file: File) => {
    const error = validateFile(file)
    if (error) return { success: false, error }

    setFiles([
      {
        isExisting: false,
        tempAttachedFile: {
          orgFileName: file.name,
          file,
        },
      },
    ])

    return { success: true }
  }, [])

  // 파일 상태 초기화(파일 삭제 시)
  const removeFile = useCallback(() => {
    setFiles([])
  }, [])

  // 삭제할 파일의 isDeleted를 true로 설정
  const markFileAsDeleted = useCallback((attachedFileId: string) => {
    setFiles(prev =>
      prev.map(f =>
        f.tempAttachedFile.attachedFileId === attachedFileId
          ? { ...f, isDeleted: true }
          : f
      )
    )
  }, [])

  // 기존에 저장되어 있는 파일
  const setExistingFiles = useCallback((existingFiles: AttachedFile[]) => {
    setFiles(
      existingFiles.map(file => ({
        isExisting: true,
        tempAttachedFile: {
          attachedFileId: file.attachedFileId,
          orgFileName: file.orgFileName,
        },
      }))
    )
  }, [])

  return {
    files,
    addFile,
    removeFile,
    markFileAsDeleted,
    setExistingFiles,
  }
}
