import { FormInput } from '@/components'
import { AttachedFile } from '@/core/dto/shared/attachFile.dto'
import { FileExtension } from '@/core/dto/shared/shared.dto'
import { IconClose, IconPaperClip } from '@components/shared/icons'
import { useFileInput } from '@hooks/shared/useFileInput'
import { Button } from 'primereact/button'
import React, { useCallback, useEffect, useMemo, useRef } from 'react'

interface Props {
  name?: string
  className?: string
  maxSize?: number
  allowedExtensions?: FileExtension[]
  helperText?: string
  disabled?: boolean
  existingFiles?: AttachedFile[]
  onFileChange?: (file: File | null) => void
  onError?: (error: string) => void
  onDeleteSuccess?: () => void
}

function FormFileInputTest({
  name,
  className,
  maxSize,
  allowedExtensions,
  helperText,
  disabled = false,
  existingFiles,
  onFileChange,
  onError,
  onDeleteSuccess,
}: Props) {
  const fileRef = useRef<HTMLInputElement>(null)

  const { files, addFile, removeFile, markFileAsDeleted, setExistingFiles } =
    useFileInput({
      maxSize,
      allowedExtensions,
    })

  // 상세 조회 시 기존 파일 세팅
  useEffect(() => {
    if (existingFiles?.length) {
      setExistingFiles(existingFiles)
    }
  }, [existingFiles])

  // 파일 삭제 시 useFileGroup의 Files 초기화
  useEffect(() => {
    if (!existingFiles || existingFiles.length === 0) {
      removeFile()
    }
  }, [existingFiles])

  // 임시 삭제가 ture인 경우 currentFile에서 제외
  const currentFile = useMemo(() => files.find(f => !f.isDeleted), [files])
  const isExistingFile = currentFile?.isExisting === true

  // accept 속성 설정
  const acceptString = useMemo(() => {
    if (!allowedExtensions?.length) return undefined
    return allowedExtensions.map(ext => `.${ext}`).join(', ')
  }, [allowedExtensions])

  // 도움말 설정
  const displayHelperText = useMemo(() => {
    if (helperText) return helperText
    const parts: string[] = []
    if (allowedExtensions?.length)
      parts.push(`파일형식: ${allowedExtensions.join(', ')}`)
    if (maxSize) parts.push(`최대 ${maxSize}MB`)
    return parts.join(' / ')
  }, [helperText, allowedExtensions, maxSize])

  // 파일 변경 이벤트
  const handleFileChange = useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      const selectedFile = e.target.files?.[0]
      if (!selectedFile) return

      const result = addFile(selectedFile)
      if (result.success) {
        onFileChange?.(selectedFile)
      } else {
        onError?.(result.error!)
      }
    },
    [addFile, onFileChange, onError]
  )

  // 파일 삭제 이벤트
  const handleDelete = useCallback(() => {
    if (!currentFile) return

    if (isExistingFile) {
      const attachedFileId = currentFile.tempAttachedFile.attachedFileId
      if (!attachedFileId) {
        onError?.('파일 ID가 없습니다.')
        return
      }

      if (fileRef.current) fileRef.current.value = ''
      markFileAsDeleted(attachedFileId)
    } else {
      if (fileRef.current) fileRef.current.value = ''
      removeFile()
    }
    onFileChange?.(null)
    onDeleteSuccess?.()
  }, [
    currentFile,
    isExistingFile,
    markFileAsDeleted,
    removeFile,
    onFileChange,
    onDeleteSuccess,
    onError,
  ])

  const handleButtonClick = useCallback(() => {
    fileRef.current?.click()
  }, [])

  useEffect(() => {
    if (!currentFile && fileRef.current) {
      fileRef.current.value = ''
    }
  }, [currentFile])

  return (
    <div className={`w-full ${className || ''}`}>
      <div className='relative flex items-center gap-x-[8px]'>
        <input
          ref={fileRef}
          type='file'
          name={name}
          disabled={disabled}
          accept={acceptString}
          className='hidden'
          onChange={handleFileChange}
        />

        <Button
          type='button'
          outlined
          severity='info'
          disabled={disabled || isExistingFile || files.length >= 1}
          onClick={handleButtonClick}
        >
          <IconPaperClip size={14} />
          파일찾기
        </Button>

        <FormInput
          readOnly
          placeholder='선택된 파일 없음'
          value={currentFile?.tempAttachedFile.orgFileName || ''}
        />

        {currentFile && !disabled && (
          <button
            type='button'
            className='absolute right-[8px]'
            onClick={handleDelete}
          >
            <IconClose size={16} width={2} />
          </button>
        )}
      </div>

      {displayHelperText && (
        <p className='mt-2 text-sm text-gray-500'>{displayHelperText}</p>
      )}
    </div>
  )
}

export default FormFileInputTest
