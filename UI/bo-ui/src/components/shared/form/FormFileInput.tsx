import { FormInput } from '@/components'
import {
  AttachedFile,
  AttachedFileType,
} from '@/core/dto/shared/attachFile.dto'
import { FileExtension } from '@/core/dto/shared/shared.dto'
import { useFileStore } from '@/store/useFileStore'
import { IconClose, IconPaperClip } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { Button } from 'primereact/button'
import React, { useCallback, useMemo, useRef } from 'react'

interface Props {
  uniqueKey: string // 파일 그룹 식별자 (필수)
  name?: string
  className?: string
  maxSize?: number // MB 단위
  allowedExtensions?: FileExtension[]
  helperText?: string
  fileType: AttachedFileType // 파일 타입
  disabled?: boolean
  onFileChange?: (file: File | null) => void // 파일 선택 시 콜백
  onError?: (error: string) => void // 에러 발생 시 콜백
  onDeleteSuccess?: () => void // 기존 파일 삭제 성공 시 콜백
}

function FormFileInput({
  uniqueKey,
  name,
  className,
  maxSize,
  allowedExtensions,
  helperText,
  fileType,
  disabled = false,
  onFileChange,
  onError,
  onDeleteSuccess,
}: Props) {
  const fileRef = useRef<HTMLInputElement>(null)
  const { openConfirm } = useDialog(DialogType.CustomDlg)

  // Zustand 스토어 사용
  const fileGroup = useFileStore(state => state.getFileGroup(uniqueKey))
  const addFile = useFileStore(state => state.addFile)
  const removeFile = useFileStore(state => state.removeFile)
  const markFileAsDeleted = useFileStore(state => state.markFileAsDeleted)

  // 현재 파일 정보
  const currentFile = fileGroup?.files[0]
  const isExistingFile = currentFile?.isExisting === true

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
    return parts.length > 0 ? parts.join(' / ') : ''
  }, [helperText, allowedExtensions, maxSize])

  // 파일 선택 처리
  const handleFileChange = useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      const selectedFile = e.target.files?.[0]
      if (!selectedFile) return

      // Zustand 스토어에 추가
      const result = addFile(uniqueKey, selectedFile, fileType, {
        maxSize,
        allowedExtensions,
      })

      if (result.success) {
        onFileChange?.(selectedFile)
      } else {
        onError?.(result.error || '파일 추가에 실패했습니다.')
      }
    },
    [
      uniqueKey,
      fileType,
      maxSize,
      allowedExtensions,
      addFile,
      onFileChange,
      onError,
    ]
  )

  // 파일 삭제
  const handleDelete = useCallback(async () => {
    if (!currentFile) return

    // 기존 파일 삭제 예정으로 마킹 (즉시 삭제 X)
    if (isExistingFile) {
      const attachedFileId = currentFile.tempAttachedFile.attachedFileId
      if (!attachedFileId) {
        onError?.('파일 ID가 없습니다.')
        return
      }

      if (
        !(await openConfirm(
          '삭제 확인',
          `"${currentFile.tempAttachedFile.orgFileName}" 파일을 삭제하시겠습니까?`
        ))
      ) {
        return
      }

      // 즉시 삭제하지 않고 마킹만
      markFileAsDeleted(uniqueKey, attachedFileId)
      onFileChange?.(null)
      onDeleteSuccess?.() // 단일 파일이므로 삭제 시 필드값 초기화 필요
    } else {
      // 새로 선택한 파일 삭제 (로컬에서만)
      if (fileRef.current) fileRef.current.value = ''
      removeFile(uniqueKey)
      onFileChange?.(null)
      onDeleteSuccess?.() // 단일 파일이므로 삭제 시 필드값 초기화 필요
    }
  }, [
    uniqueKey,
    currentFile,
    isExistingFile,
    removeFile,
    markFileAsDeleted,
    onFileChange,
    onDeleteSuccess,
    onError,
  ])

  // 파일 찾기 버튼 클릭
  const handleButtonClick = useCallback(() => {
    if (fileRef.current) {
      fileRef.current.value = ''
      fileRef.current.click()
    }
  }, [])

  return (
    <div className={`w-full ${className || ''}`}>
      <div className='relative flex items-center gap-x-[8px]'>
        <input
          accept={acceptString}
          className='hidden'
          disabled={disabled}
          name={name}
          ref={fileRef}
          type='file'
          onChange={handleFileChange}
        />
        <Button
          disabled={disabled || isExistingFile}
          severity='info'
          type='button'
          outlined
          onClick={handleButtonClick}
        >
          <IconPaperClip size={14} />
          파일찾기
        </Button>
        <FormInput
          placeholder='선택된 파일 없음'
          value={currentFile?.tempAttachedFile.orgFileName || ''}
          readOnly
        />
        {currentFile && !disabled && (
          <button
            className='absolute right-[8px]'
            type='button'
            onClick={handleDelete}
          >
            <IconClose size={16} width={2} />
          </button>
        )}
        {/*{isExistingFile && (*/}
        {/*  <span className='text-sm text-gray-500'>(기존 파일)</span>*/}
        {/*)}*/}
      </div>

      {/* Helper Text */}
      {displayHelperText && (
        <p className='mt-2 text-sm text-gray-500'>{displayHelperText}</p>
      )}
    </div>
  )
}

export default FormFileInput
