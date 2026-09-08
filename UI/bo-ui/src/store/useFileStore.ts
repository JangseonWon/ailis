import {
  AttachedFile,
  AttachedFileType,
} from '@/core/dto/shared/attachFile.dto'
import { FileExtension } from '@/core/dto/shared/shared.dto'
import { create } from 'zustand'

/**
 * 파일 아이템 타입
 */
export interface FileItem {
  file: File
  fileType: AttachedFileType
  tempAttachedFile: AttachedFile // 화면 표시용 임시 정보
  uploadedAttachedFile?: AttachedFile // 업로드 완료 후 실제 정보
  isExisting?: boolean // 기존 파일 여부 (true: 기존 파일, false/undefined: 새 파일)
}

/**
 * 파일 그룹 정보
 */
export interface FileGroup {
  uniqueKey: string
  fileType: AttachedFileType
  files: FileItem[]
  deletedFileIds: string[] // 삭제 예정 파일 ID 목록
  maxSize?: number // MB 단위
  maxCount?: number
  allowedExtensions?: FileExtension[]
  attachedFileGroupId?: string // 업로드 완료 후 그룹 ID
}

/**
 * 파일 스토어 상태
 */
interface FileStoreState {
  // 파일 그룹들 (key: uniqueKey)
  fileGroups: Record<string, FileGroup>

  // 파일 추가
  addFile: (
    uniqueKey: string,
    file: File,
    fileType: AttachedFileType,
    options?: {
      maxSize?: number
      maxCount?: number
      allowedExtensions?: FileExtension[]
    }
  ) => { success: boolean; error?: string }

  // 여러 파일 추가 (다중 파일용)
  addFiles: (
    uniqueKey: string,
    files: File[],
    fileType: AttachedFileType,
    options?: {
      maxSize?: number
      maxCount?: number
      allowedExtensions?: FileExtension[]
    }
  ) => { success: boolean; error?: string }

  // 파일 삭제 (단일 파일: index 생략, 다중 파일: index 지정)
  removeFile: (uniqueKey: string, index?: number) => void

  // 파일 그룹 전체 삭제
  clearFiles: (uniqueKey: string) => void

  // 파일 그룹 가져오기
  getFileGroup: (uniqueKey: string) => FileGroup | undefined

  // 파일 목록 가져오기
  getFiles: (uniqueKey: string) => FileItem[]

  // 업로드 완료 후 정보 업데이트
  updateUploadedFiles: (
    uniqueKey: string,
    attachedFileGroupId: string,
    uploadedFiles: AttachedFile[]
  ) => void

  // attachedFileGroupId 설정
  setAttachedFileGroupId: (
    uniqueKey: string,
    attachedFileGroupId: string | null
  ) => void

  // 기존 파일 설정
  setExistingFiles: (
    uniqueKey: string,
    existingFiles: AttachedFile[],
    fileType: AttachedFileType
  ) => void

  // 기존 파일 삭제
  removeExistingFile: (uniqueKey: string, attachedFileId: string) => void

  // 삭제 예정으로 마킹 (즉시 삭제 X)
  markFileAsDeleted: (uniqueKey: string, attachedFileId: string) => void

  // 삭제 예정 파일 ID 목록 가져오기
  getDeletedFileIds: (uniqueKey: string) => string[]

  // 삭제 예정 목록 초기화
  clearDeletedFileIds: (uniqueKey: string) => void

  // 전체 스토어 초기화
  reset: () => void
}

/**
 * 파일 검증 함수
 */
function validateFile(
  file: File,
  options?: {
    maxSize?: number
    allowedExtensions?: FileExtension[]
  }
): string | null {
  const { maxSize, allowedExtensions } = options || {}

  // 파일 크기 검증
  if (maxSize) {
    const maxBytes = maxSize * 1024 * 1024
    if (file.size > maxBytes) {
      return `${file.name}: 파일 크기는 ${maxSize}MB 이하여야 합니다.`
    }
  }

  // 확장자 검증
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
 * 임시 AttachedFile 생성 (화면 표시용)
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
 * 파일 스토어
 */
export const useFileStore = create<FileStoreState>((set, get) => ({
  fileGroups: {},

  addFile: (uniqueKey, file, fileType, options) => {
    const state = get()
    const existingGroup = state.fileGroups[uniqueKey]

    // 검증
    const validationError = validateFile(file, options)
    if (validationError) {
      return { success: false, error: validationError }
    }

    // 단일 파일: 기존 파일 대체
    const fileItem: FileItem = {
      file,
      fileType,
      tempAttachedFile: createTempAttachedFile(file, fileType),
    }

    const newGroup: FileGroup = {
      uniqueKey,
      fileType,
      files: [fileItem],
      deletedFileIds: existingGroup?.deletedFileIds || [],
      maxSize: options?.maxSize,
      maxCount: 1,
      allowedExtensions: options?.allowedExtensions,
      attachedFileGroupId: existingGroup?.attachedFileGroupId,
    }

    set({
      fileGroups: {
        ...state.fileGroups,
        [uniqueKey]: newGroup,
      },
    })

    return { success: true }
  },

  addFiles: (uniqueKey, files, fileType, options) => {
    const state = get()
    const existingGroup = state.fileGroups[uniqueKey]
    const existingFiles = existingGroup?.files || []

    // 최대 개수 검증
    const maxCount = options?.maxCount || 10
    if (existingFiles.length + files.length > maxCount) {
      return {
        success: false,
        error: `최대 ${maxCount}개의 파일만 첨부 가능합니다.`,
      }
    }

    // 각 파일 검증
    for (const file of files) {
      const validationError = validateFile(file, options)
      if (validationError) {
        return { success: false, error: validationError }
      }
    }

    // 파일 아이템 생성
    const newFileItems: FileItem[] = files.map(file => ({
      file,
      fileType,
      tempAttachedFile: createTempAttachedFile(file, fileType),
    }))

    const newGroup: FileGroup = {
      uniqueKey,
      fileType,
      files: [...existingFiles, ...newFileItems],
      deletedFileIds: existingGroup?.deletedFileIds || [],
      maxSize: options?.maxSize,
      maxCount: options?.maxCount,
      allowedExtensions: options?.allowedExtensions,
      attachedFileGroupId: existingGroup?.attachedFileGroupId,
    }

    set({
      fileGroups: {
        ...state.fileGroups,
        [uniqueKey]: newGroup,
      },
    })

    return { success: true }
  },

  removeFile: (uniqueKey, index) => {
    const state = get()
    const group = state.fileGroups[uniqueKey]

    if (!group) return

    let newFiles: FileItem[]

    if (index === undefined) {
      // 단일 파일: 전체 삭제
      newFiles = []
    } else {
      // 다중 파일: 특정 인덱스 삭제
      newFiles = group.files.filter((_, i) => i !== index)
    }

    if (newFiles.length === 0) {
      // 파일이 모두 삭제되면 그룹도 삭제
      const { [uniqueKey]: _, ...rest } = state.fileGroups
      set({ fileGroups: rest })
    } else {
      set({
        fileGroups: {
          ...state.fileGroups,
          [uniqueKey]: {
            ...group,
            files: newFiles,
          },
        },
      })
    }
  },

  clearFiles: (uniqueKey) => {
    const state = get()
    const { [uniqueKey]: _, ...rest } = state.fileGroups
    set({ fileGroups: rest })
  },

  getFileGroup: (uniqueKey) => {
    return get().fileGroups[uniqueKey]
  },

  getFiles: (uniqueKey) => {
    return get().fileGroups[uniqueKey]?.files || []
  },

  updateUploadedFiles: (uniqueKey, attachedFileGroupId, uploadedFiles) => {
    const state = get()
    const group = state.fileGroups[uniqueKey]

    if (!group) return

    // 업로드된 파일 정보로 업데이트
    const updatedFiles = group.files.map((fileItem, index) => ({
      ...fileItem,
      uploadedAttachedFile: uploadedFiles[index],
    }))

    set({
      fileGroups: {
        ...state.fileGroups,
        [uniqueKey]: {
          ...group,
          files: updatedFiles,
          attachedFileGroupId,
        },
      },
    })
  },

  setAttachedFileGroupId: (uniqueKey, attachedFileGroupId) => {
    const state = get()
    const group = state.fileGroups[uniqueKey]

    if (!group) return

    set({
      fileGroups: {
        ...state.fileGroups,
        [uniqueKey]: {
          ...group,
          attachedFileGroupId: attachedFileGroupId || undefined,
        },
      },
    })
  },

  setExistingFiles: (uniqueKey, existingFiles, fileType) => {
    const state = get()
    const existingGroup = state.fileGroups[uniqueKey]

    // 기존 파일을 FileItem 형식으로 변환
    const existingFileItems: FileItem[] = existingFiles.map(attachedFile => ({
      file: new File([], attachedFile.orgFileName, { type: attachedFile.mimeType || '' }), // 더미 File 객체
      fileType,
      tempAttachedFile: attachedFile,
      uploadedAttachedFile: attachedFile,
      isExisting: true,
    }))

    set({
      fileGroups: {
        ...state.fileGroups,
        [uniqueKey]: {
          uniqueKey,
          fileType,
          files: existingFileItems,
          deletedFileIds: [],
          maxSize: existingGroup?.maxSize,
          maxCount: existingGroup?.maxCount,
          allowedExtensions: existingGroup?.allowedExtensions,
          attachedFileGroupId: existingGroup?.attachedFileGroupId,
        },
      },
    })
  },

  removeExistingFile: (uniqueKey, attachedFileId) => {
    const state = get()
    const group = state.fileGroups[uniqueKey]

    if (!group) return

    const newFiles = group.files.filter(
      fileItem => fileItem.tempAttachedFile.attachedFileId !== attachedFileId
    )

    if (newFiles.length === 0) {
      // 파일이 모두 삭제되면 그룹도 삭제
      const { [uniqueKey]: _, ...rest } = state.fileGroups
      set({ fileGroups: rest })
    } else {
      set({
        fileGroups: {
          ...state.fileGroups,
          [uniqueKey]: {
            ...group,
            files: newFiles,
          },
        },
      })
    }
  },

  markFileAsDeleted: (uniqueKey, attachedFileId) => {
    const state = get()
    const group = state.fileGroups[uniqueKey]

    if (!group) return

    // 이미 삭제 예정 목록에 있는지 확인
    if (group.deletedFileIds.includes(attachedFileId)) return

    set({
      fileGroups: {
        ...state.fileGroups,
        [uniqueKey]: {
          ...group,
          deletedFileIds: [...group.deletedFileIds, attachedFileId],
          // UI에서 숨기기 위해 files에서도 제거
          files: group.files.filter(
            fileItem => fileItem.tempAttachedFile.attachedFileId !== attachedFileId
          ),
        },
      },
    })
  },

  getDeletedFileIds: (uniqueKey) => {
    return get().fileGroups[uniqueKey]?.deletedFileIds || []
  },

  clearDeletedFileIds: (uniqueKey) => {
    const state = get()
    const group = state.fileGroups[uniqueKey]

    if (!group) return

    set({
      fileGroups: {
        ...state.fileGroups,
        [uniqueKey]: {
          ...group,
          deletedFileIds: [],
        },
      },
    })
  },

  reset: () => {
    set({ fileGroups: {} })
  },
}))