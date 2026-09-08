import {
  AttachedFile,
  AttachedFileType,
} from '@/core/dto/shared/attachFile.dto'
import { FileExtension } from '@/core/dto/shared/shared.dto'
import { useCallback, useState } from 'react'

export interface FileItem {
  file: File
  fileType: AttachedFileType
  tempAttachedFile: AttachedFile // 화면 표시용 임시 정보
  uploadedAttachedFile?: AttachedFile // 업로드 완료 후 실제 정보
  isExisting?: boolean // 기존 파일 여부 (true: 기존 파일, false/undefined: 새 파일)
}

interface UseFileMultiInputOptions {
  maxSize?: number // 최대 업로드 가능 용량
  maxCount?: number // 최대 업로드 가능 수
  allowedExtensions?: FileExtension[] // 업로드 가능한 파일 확장자
  fileType: AttachedFileType // 상태관리용 업무 구분, (isRprs true: type으로 필터링 -> maxCount 1로 제한)
}

/**
 * 임시 첨부파일 객체 생성 함수
 * - 화면 파일 정보 표시 및 DTO 구조 생성용
 * - 서버 할당 값은 빈값으로 초기화
 */
function createTempAttachedFile(
  file: File,
  fileType: AttachedFileType
): AttachedFile {
  return {
    attachedFileId: '',
    attachedFileGroupId: '',
    fileType,
    filePath: '',
    fileName: file.name,
    orgFileName: file.name,
    fileExtension: file.name.split('.').pop(),
    fileSize: file.size,
    mimeType: file.type,
    useYn: true,
    creator: '',
    creatorNm: '',
    createDtime: new Date().toISOString(),
    updater: '',
    updateDtime: new Date().toISOString(),
  }
}

/**
 * 파일 유효성 검사 함수
 * - 최대 용량, 확장자 체크
 * - 성공: null, 실패: error message
 */
function validateFile(
  file: File,
  options?: {
    maxSize?: number
    allowedExtensions?: FileExtension[]
  }
): string | null {
  const { maxSize, allowedExtensions } = options || {}

  // 파일 최대 용량 체크
  if (maxSize) {
    const maxBytes = maxSize * 1024 * 1024
    if (file.size > maxBytes) {
      return `${file.name}: 파일 크기는 ${maxSize}MB 이하여야 합니다.`
    }
  }

  // 파일 확장자 체크
  if (allowedExtensions && allowedExtensions.length > 0) {
    const fileName = file.name
    const fileSplit = fileName.includes('.') ? fileName.split('.') : []
    const extension = fileSplit.length
      ? fileSplit[fileSplit.length - 1]?.toLowerCase()
      : ''

    if (!extension) {
      return `${file.name}: 파일 확장자가 지정되지 않았습니다.`
    }

    if (!allowedExtensions.includes(extension as FileExtension)) {
      return `${file.name}: 허용되지 않는 파일 확장자입니다. (${allowedExtensions.join(', ')})`
    }
  }

  return null
}

/**
 * 다중 파일 업로드 상태 관리 훅
 * - 용량/확장자/개수 검증
 * - 신규 파일 및 기존 파일 통합
 * - 삭제된 기존 파일 ID 추적
 * - 현재 훅 인스턴스에 지정된 fileType 기반의 독립적 상태 제어
 */
export const useFileMultiInput = ({
  maxSize,
  maxCount = 10,
  allowedExtensions,
  fileType,
}: UseFileMultiInputOptions) => {
  const [files, setFiles] = useState<FileItem[]>([]) // 전체 파일 리스트 (신규 + 기존 통합)
  const [deletedFileIds, setDeletedFileIds] = useState<string[]>([]) // 삭제된 기존 파일 ID 목록

  /**
   * 신규 파일 추가 함수
   * - 파일 최대 갯수 계산 및 검증
   * - 용량/확장자 검증
   * - 객체 변환
   */
  const addFiles = useCallback(
    (newFiles: File[]): { success: boolean; error?: string } => {
      // 현재 관리 중인 fileType과 일치하는 유효한 파일 개수 계산
      const currentTypeFilesCount = files.filter(
        f =>
          f.tempAttachedFile.fileType === fileType && f.tempAttachedFile.useYn
      ).length

      // 1. 개수 검증
      if (currentTypeFilesCount + newFiles.length > maxCount) {
        return {
          success: false,
          error: `최대 ${maxCount}개의 파일만 첨부 가능합니다.`,
        }
      }

      // 용량, 확장자 검증
      for (const file of newFiles) {
        const validationError = validateFile(file, {
          maxSize,
          allowedExtensions,
        })
        if (validationError) {
          return { success: false, error: validationError }
        }
      }

      // 3. File -> FileItem으로 변환
      const newFileItems: FileItem[] = newFiles.map(file => ({
        file,
        fileType,
        tempAttachedFile: createTempAttachedFile(file, fileType),
      }))

      setFiles(prev => [...prev, ...newFileItems])
      return { success: true }
    },
    [files.length, maxSize, maxCount, allowedExtensions]
  )

  /**
   * 파일 삭제 함수 1
   * - UI 상에서만 제거
   * - 신규 파일을 삭제한 경우 해당 함수만 호출
   */
  const removeFile = useCallback((index: number) => {
    setFiles(prev => prev.filter((_, i) => i !== index))
  }, [])

  /**
   * 파일 삭제 함수 2
   * - 삭제 시 Id를 리스트로 저장
   * - 기본 파일을 삭제하는 경우 1, 2 모두 호출
   */
  const markFileAsDeleted = useCallback((attachedFileId: string) => {
    setDeletedFileIds(prev => {
      if (prev.includes(attachedFileId)) {
        return prev
      }
      return [...prev, attachedFileId]
    })
  }, [])

  /**
   * 기존 파일 데이터 세팅
   * - 수정 모드 진입 시 호출
   * - DB 데이터 -> FileItem 변환
   * - File 객체를 빈 값으로 생성
   */
  const setExistingFiles = useCallback((existingFiles: AttachedFile[]) => {
    const existingFileItems: FileItem[] = existingFiles.map(file => ({
      file: new File([], file.orgFileName), // 기존 파일은 바이너리가 없으므로 빈 파일 객체 생성
      fileType,
      tempAttachedFile: file,
      uploadedAttachedFile: file,
      isExisting: true, // 기존 파일 표시
    }))
    setFiles(existingFileItems)
    setDeletedFileIds([]) // 기존 파일 로드 시 삭제 목록 초기화
  }, [])

  /**
   * 파일 단위 포맷팅
   * - Byte -> B || KB || MB
   */
  const formatFileSize = useCallback((bytes: number): string => {
    if (bytes < 1024) return `${bytes} B`
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
  }, [])

  return {
    files,
    deletedFileIds,
    addFiles,
    removeFile,
    markFileAsDeleted,
    setExistingFiles,
    formatFileSize,
  }
}
