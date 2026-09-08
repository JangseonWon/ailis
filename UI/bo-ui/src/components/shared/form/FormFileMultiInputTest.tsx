import {
  AttachedFile,
  AttachedFileType,
} from '@/core/dto/shared/attachFile.dto'
import { FileExtension } from '@/core/dto/shared/shared.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import { IconClose, IconFile, IconPaperClip } from '@components/shared/icons'
import { useFileMultiInput } from '@hooks/shared/useFileMultiInput'
import type { FileItem } from '@hooks/shared/useFileMultiInput'
import { resolveDownloadFileName } from '@utils/shared/attachFile.utils'
import { Button } from 'primereact/button'
import React, { useCallback, useEffect, useMemo, useRef } from 'react'

export type { FileItem }

interface Props {
  name?: string
  className?: string
  maxSize?: number
  maxCount?: number
  allowedExtensions?: FileExtension[]
  helperText?: string
  disabled?: boolean
  existingFiles?: AttachedFile[]
  onFileChange?: (files: FileItem[]) => void
  onError?: (error: string) => void
  onDeleteSuccess?: () => void // 파일 ID 없이 호출
  isRprs?: boolean // 대표 파일 모드 여부(true: 대표 파일만 노출, false: 일반 파일만 노출)
  rprsFileType?: string // 대표 파일 Type(대표 파일 여부를 type으로 구분)
  fileType?: AttachedFileType // 기본: NOTICE
  isDownloadable?: boolean // 다운로드 가능 여부(true: 파일명 클릭 시 다운로드 됨), 기본: false
}

/**
 * 다중 파일 업로드 컴포넌트
 * - 파일 추가/삭제/다운로드 및 유효성 검사
 * - 대표 파일(isRprs) 모드를 통해 특정 카테고리 파일만 분리 노출 가능
 */
function FormFileMultiInput({
  name,
  className,
  maxSize,
  maxCount = 10,
  allowedExtensions,
  helperText,
  disabled = false,
  existingFiles,
  onFileChange,
  onError,
  onDeleteSuccess,
  isRprs,
  rprsFileType,
  fileType = 'NOTICE',
  isDownloadable = false,
}: Props) {
  const fileInputRef = useRef<HTMLInputElement>(null)

  const {
    files,
    addFiles,
    removeFile,
    markFileAsDeleted,
    setExistingFiles,
    formatFileSize,
  } = useFileMultiInput({
    maxSize,
    maxCount: isRprs ? 1 : maxCount, // 대표 파일 모드일 경우 최대 개수를 1개
    allowedExtensions,
    fileType: fileType,
  })

  // 상세 조회 시 기존 파일 세팅
  useEffect(() => {
    setExistingFiles(existingFiles || [])
  }, [existingFiles, setExistingFiles])

  // 파일 변경 시 부모 컴포넌트에 알림
  useEffect(() => {
    onFileChange?.(files)
  }, [files, onFileChange])

  /**
   * 화면에 표시할 파일 목록 계산
   * - isRprs에 따라 파일 필터링(true: 대표 파일만, false: 일반 파일만)
   */
  const displayFiles = useMemo(() => {
    if (isRprs === undefined) {
      return files
    }

    // 대표 파일 모드면 타입이 일치하는 것만, 아니면 일치하지 않는 것만 노출
    return files.filter(fileItem => {
      const isThisFileRprs = fileItem.tempAttachedFile.fileType === rprsFileType
      return isRprs === isThisFileRprs
    })
  }, [files, isRprs, rprsFileType])

  const acceptString = useMemo(() => {
    if (!allowedExtensions || allowedExtensions.length === 0) return undefined
    return allowedExtensions.map(ext => `.${ext}`).join(', ')
  }, [allowedExtensions])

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
      parts.push(`최대 ${isRprs ? 1 : maxCount}개`)
    }
    return parts.length > 0 ? parts.join(' / ') : ''
  }, [helperText, allowedExtensions, maxSize, maxCount])

  /**
   * 파일 선택 핸들러
   * - 브라우저 파일 탐색기에서 선택된 파일들을 훅에 전달
   * - 에러 발생 시 onError 콜백
   */
  const handleFileChange = useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      const newFiles = Array.from(e.target.files || [])
      if (newFiles.length === 0) return

      const result = addFiles(newFiles)
      if (!result.success) {
        onError?.(result.error!)
      }

      // 동일한 파일 재선택이 가능하도록 input value 초기화
      if (fileInputRef.current) {
        fileInputRef.current.value = ''
      }
    },
    [addFiles, onError]
  )

  const handleButtonClick = useCallback(() => {
    fileInputRef.current?.click()
  }, [])

  /**
   * 파일 삭제 핸들러
   * - 신규 파일: 상태에서 즉시 제거
   * - 기존 파일: Id를 리스트로 저장
   */
  const handleRemoveFile = useCallback(
    (targetFile: FileItem) => {
      // 전체 files 목록에서 target file 찾기
      const actualIndex = files.findIndex(f => f === targetFile)

      if (actualIndex === -1) return

      const fileItem = files[actualIndex]

      if (fileItem.isExisting) {
        const attachedFileId = fileItem.tempAttachedFile.attachedFileId
        if (!attachedFileId) {
          onError?.('파일 ID가 없습니다.')
          return
        }

        // 삭제 목록에 추가
        markFileAsDeleted(attachedFileId)
      }

      // 파일 목록에서 제거
      removeFile(actualIndex)

      // FormFileInputTest와 동일하게 파일 ID 없이 호출
      onDeleteSuccess?.()
    },
    [files, removeFile, markFileAsDeleted, onError, onDeleteSuccess]
  )

  /**
   * 파일 다운로드 실행
   * - 서버 API를 호출하여 받은 Blob 데이터를 브라우저 다운로드로 연결
   */
  const handleDownload = useCallback(async (file: AttachedFile) => {
    if (!file.attachedFileId) {
      return
    }

    try {
      const response = await attachFileService.downloadFile(file.attachedFileId)

      // Blob URL 생성 및 다운로드
      const url = URL.createObjectURL(response.data)
      const a = document.createElement('a')
      a.href = url
      a.download = resolveDownloadFileName(file.orgFileName, file.fileExtension)
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url) // 메모리 해제
    } catch (error) {
    }
  }, [])

  return (
    <div className={`w-full ${className || ''}`}>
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
          {isRprs !== undefined
            ? ` 파일찾기 (${displayFiles.length}/${isRprs ? 1 : maxCount})`
            : ` 파일찾기${files.length > 0 ? ` (${files.length}/${isRprs ? 1 : maxCount})` : ''}`}
        </Button>
      </div>

      {displayFiles.length > 0 && (
        <div className='mt-2 w-full space-y-[8px] border border-[#E9E9E9] p-[8px]'>
          {displayFiles.map((fileItem, index) => (
            <div
              className='flex items-center justify-between gap-[8px]'
              key={index}
            >
              <div className='flex min-w-0 flex-1 items-center gap-[8px]'>
                <IconFile size={16} />
                <div
                  className={`min-w-0 flex-1 ${
                    isDownloadable ? 'cursor-pointer' : 'cursor-default'
                  }`}
                  onClick={() =>
                    isDownloadable && handleDownload(fileItem.tempAttachedFile)
                  }
                >
                  <p className='truncate text-sm'>
                    {fileItem.tempAttachedFile.orgFileName}
                    {fileItem.isExisting && (
                      <span className='ml-2 text-xs text-gray-500'>
                        {isRprs ? '(대표)' : '(기존)'}
                      </span>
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
                  onClick={() => handleRemoveFile(fileItem)}
                >
                  <IconClose size={16} width={2} />
                </button>
              )}
            </div>
          ))}
        </div>
      )}

      {displayHelperText && (
        <p className='mt-2 text-sm text-gray-500'>{displayHelperText}</p>
      )}
    </div>
  )
}

export default FormFileMultiInput
