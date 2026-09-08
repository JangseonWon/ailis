import {
  AttachedFile,
  AttachedFileType,
} from '@/core/dto/shared/attachFile.dto'
import { FileExtension } from '@/core/dto/shared/shared.dto'
import { useFileStore } from '@/store/useFileStore'
import { IconClose, IconFile, IconPaperClip } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { Button } from 'primereact/button'
import React, { useCallback, useMemo, useRef } from 'react'

interface Props {
  uniqueKey: string // 파일 그룹 식별자 (필수)
  name?: string
  maxSize?: number // MB 단위
  maxCount?: number // 최대 파일 개수
  allowedExtensions?: FileExtension[]
  helperText?: string
  fileType: AttachedFileType // 파일 타입
  disabled?: boolean
  onFileChange?: (files: File[]) => void // 파일 선택 시 콜백
  onError?: (error: string) => void // 에러 발생 시 콜백
  onDeleteSuccess?: () => void // 기존 파일 삭제 성공 시 콜백
}

function FormFileMultiInput({
  uniqueKey,
  name,
  maxSize,
  maxCount = 10,
  allowedExtensions,
  helperText,
  fileType,
  disabled = false,
  onFileChange,
  onError,
  onDeleteSuccess,
}: Props) {
  const fileInputRef = useRef<HTMLInputElement>(null)
  const { openConfirm } = useDialog(DialogType.CustomDlg)

  // Zustand 스토어 사용
  const fileGroup = useFileStore(state => state.getFileGroup(uniqueKey))
  const addFiles = useFileStore(state => state.addFiles)
  const removeFile = useFileStore(state => state.removeFile)
  const markFileAsDeleted = useFileStore(state => state.markFileAsDeleted)

  // 현재 파일 목록
  const fileItems = fileGroup?.files || []

  // 파일 확장자 accept 문자열 생성
  const acceptString = useMemo(() => {
    if (!allowedExtensions || allowedExtensions.length === 0) return undefined
    return allowedExtensions.map(ext => `.${ext}`).join(', ')
  }, [allowedExtensions])

  // Helper text 자동 생성
  const displayHelperText = useMemo(() => {
    if (helperText) return helperText

    const parts: string[] = []
    if (allowedExtensions && allowedExtensions.length > 0) {
      parts.push(`파일형식: ${allowedExtensions.join(', ')}`)
    }
    if (maxSize) {
      parts.push(`최대 ${maxSize}MB`)
    }
    if (maxCount) {
      parts.push(`최대 ${maxCount}개`)
    }
    return parts.length > 0 ? parts.join(' / ') : ''
  }, [helperText, allowedExtensions, maxSize, maxCount])

  // 파일 선택 처리
  const handleFileChange = useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      const newFiles = Array.from(e.target.files || [])
      if (newFiles.length === 0) return

      // Zustand 스토어에 추가
      const result = addFiles(uniqueKey, newFiles, fileType, {
        maxSize,
        maxCount,
        allowedExtensions,
      })

      if (result.success) {
        onFileChange?.(newFiles)
      } else {
        onError?.(result.error || '파일 추가에 실패했습니다.')
      }

      // input value 초기화 (같은 파일 재선택 가능하도록)
      if (fileInputRef.current) fileInputRef.current.value = ''
    },
    [
      uniqueKey,
      fileType,
      maxSize,
      maxCount,
      allowedExtensions,
      addFiles,
      onFileChange,
      onError,
    ]
  )

  // 파일 찾기 버튼 클릭
  const handleButtonClick = useCallback(() => {
    fileInputRef.current?.click()
  }, [])

  // 개별 파일 삭제
  const handleRemoveFile = useCallback(
    async (index: number) => {
      const fileItem = fileItems[index]
      if (!fileItem) return

      // 기존 파일 삭제 예정으로 마킹 (즉시 삭제 X)
      if (fileItem.isExisting) {
        const attachedFileId = fileItem.tempAttachedFile.attachedFileId
        if (!attachedFileId) {
          onError?.('파일 ID가 없습니다.')
          return
        }

        if (!(await openConfirm('삭제 확인', `"${fileItem.tempAttachedFile.orgFileName}" 파일을 삭제하시겠습니까?`))) {
          return
        }

        // 즉시 삭제하지 않고 마킹만
        markFileAsDeleted(uniqueKey, attachedFileId)

        const remainingFiles = fileItems
          .filter((_, i) => i !== index)
          .filter(item => !item.isExisting)
          .map(item => item.file)
        onFileChange?.(remainingFiles)
      } else {
        // 새로 선택한 파일 삭제 (로컬에서만)
        removeFile(uniqueKey, index)
        onFileChange?.(fileItems.filter((_, i) => i !== index).map(item => item.file))
      }
    },
    [uniqueKey, fileItems, removeFile, markFileAsDeleted, onFileChange, onError]
  )

  // 파일 크기 포맷팅
  const formatFileSize = useCallback((bytes: number): string => {
    if (bytes < 1024) return `${bytes} B`
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
  }, [])

  return (
    <div className='w-full'>
      <input
        accept={acceptString}
        className='hidden'
        disabled={disabled}
        multiple
        name={name}
        ref={fileInputRef}
        type='file'
        onChange={handleFileChange}
      />
      <div className='flex gap-2'>
        <Button
          disabled={disabled}
          severity='info'
          type='button'
          outlined
          onClick={handleButtonClick}
        >
          <IconPaperClip size={14} />
          {`파일찾기${fileItems.length > 0 ? ` (${fileItems.length}/${maxCount})` : ''}`}
        </Button>
      </div>

      {/* 파일 목록 */}
      {fileItems.length > 0 && (
        <div className='mt-2 w-full space-y-[8px] border border-[#E9E9E9] p-[8px]'>
          {fileItems.map((fileItem, index) => (
            <div
              className='flex items-center justify-between gap-[8px]'
              key={index}
            >
              <div className='flex min-w-0 flex-1 items-center gap-[8px]'>
                <IconFile size={16} />
                <div className='min-w-0 flex-1'>
                  <p className='truncate text-sm'>
                    {fileItem.tempAttachedFile.orgFileName}
                    {fileItem.isExisting && (
                      <span className='ml-2 text-xs text-gray-500'>(기존)</span>
                    )}
                  </p>
                  {fileItem.tempAttachedFile.fileSize && (
                    <p className='text-xs text-gray-500'>
                      {formatFileSize(fileItem.tempAttachedFile.fileSize)}
                    </p>
                  )}
                </div>
              </div>
              {!disabled && (
                <button
                  className='h-[16px] w-[16px] flex-shrink-0'
                  type='button'
                  onClick={() => handleRemoveFile(index)}
                >
                  <IconClose size={16} width={2} />
                </button>
              )}
            </div>
          ))}
        </div>
      )}

      {/* Helper Text */}
      {displayHelperText && (
        <p className='mt-2 text-sm text-gray-500'>{displayHelperText}</p>
      )}
    </div>
  )
}

export default FormFileMultiInput