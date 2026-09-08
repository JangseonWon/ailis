import { AttachedFile } from '@/core/dto/shared/attachFile.dto'
import attachFileService from '@/core/services/shared/attachFile.service'
import { IconClose, IconDownload, IconFile } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { resolveDownloadFileName } from '@utils/shared/attachFile.utils'
import { Button } from 'primereact/button'
import React, { useCallback, useEffect, useState } from 'react'

interface Props {
  // 옵션 1: attachedFileGroupId로 자동 조회
  attachedFileGroupId?: string
  // 옵션 2: 직접 파일 목록 전달 (기존 방식 유지)
  files?: AttachedFile[]
  onDownload?: (file: AttachedFile) => void
  showFileSize?: boolean
  showUploadInfo?: boolean
  onDownloadError?: (error: Error) => void
  // 삭제 기능
  editable?: boolean // 삭제 버튼 표시 여부
  onDelete?: (file: AttachedFile) => void // 삭제 콜백
  onDeleteError?: (error: Error) => void // 삭제 에러 콜백
}

function FormFileUploadList({
  attachedFileGroupId,
  files = [],
  onDownload,
  showFileSize = false,
  showUploadInfo = false,
  onDownloadError,
  editable = false,
  onDelete,
  onDeleteError,
}: Props) {
  const { openConfirm } = useDialog(DialogType.CustomDlg)
  const [downloadingId, setDownloadingId] = useState<string | null>(null)
  const [deletingId, setDeletingId] = useState<string | null>(null)
  const [fetchedFiles, setFetchedFiles] = useState<AttachedFile[]>([])
  const [isLoading, setIsLoading] = useState(false)
  const [errorMsg, setErrorMsg] = useState<string>('')

  // 파일 크기 포맷팅 (hooks는 early return 이전에 선언)
  const formatFileSize = useCallback((bytes: number): string => {
    if (bytes < 1024) return `${bytes} B`
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
  }, [])

  // 파일 다운로드 핸들러 (hooks는 early return 이전에 선언)
  const handleDownload = useCallback(
    async (file: AttachedFile) => {
      if (onDownload) {
        onDownload(file)
        return
      }

      // 기본 다운로드 로직
      if (!file.attachedFileId) {
        const error = new Error('파일 ID가 없습니다.')
        onDownloadError?.(error)
        return
      }

      setDownloadingId(file.attachedFileId)

      try {
        const response = await attachFileService.downloadFile(
          file.attachedFileId
        )

        // Blob URL 생성 및 다운로드
        const url = URL.createObjectURL(response.data)
        const a = document.createElement('a')
        a.href = url
        a.download = resolveDownloadFileName(file.orgFileName, file.fileExtension)
        document.body.appendChild(a)
        a.click()
        document.body.removeChild(a)
        URL.revokeObjectURL(url)
      } catch (error) {
        const errorMessage =
          error instanceof Error ? error.message : '파일 다운로드에 실패했습니다.'
        onDownloadError?.(
          error instanceof Error ? error : new Error(errorMessage)
        )
      } finally {
        setDownloadingId(null)
      }
    },
    [onDownload, onDownloadError]
  )

  // 파일 삭제 핸들러
  const handleDelete = useCallback(
    async (file: AttachedFile) => {
      if (!file.attachedFileId) {
        const error = new Error('파일 ID가 없습니다.')
        onDeleteError?.(error)
        return
      }

      if (!(await openConfirm('삭제 확인', `"${file.orgFileName}" 파일을 삭제하시겠습니까?`))) {
        return
      }

      setDeletingId(file.attachedFileId)

      try {
        if (onDelete) {
          // 커스텀 삭제 핸들러 사용
          onDelete(file)
        } else {
          // 기본 삭제 로직
          await attachFileService.deleteAttachedFile(file.attachedFileId)

          // 로컬 상태 업데이트
          if (attachedFileGroupId) {
            setFetchedFiles(prev =>
              prev.filter(f => f.attachedFileId !== file.attachedFileId)
            )
          }
        }
      } catch (error) {
        const errorMessage =
          error instanceof Error ? error.message : '파일 삭제에 실패했습니다.'
        onDeleteError?.(
          error instanceof Error ? error : new Error(errorMessage)
        )
      } finally {
        setDeletingId(null)
      }
    },
    [onDelete, onDeleteError, attachedFileGroupId]
  )

  // attachedFileGroupId로 파일 목록 조회
  useEffect(() => {
    if (!attachedFileGroupId) {
      setFetchedFiles([])
      return
    }

    const fetchFiles = async () => {
      setIsLoading(true)
      setErrorMsg('')

      try {
        const response = await attachFileService.getFilesByGroupId(
          attachedFileGroupId
        )
        setFetchedFiles(response.data || [])
      } catch (error) {
        const errorMessage =
          error instanceof Error ? error.message : '파일 목록 조회에 실패했습니다.'
        setErrorMsg(errorMessage)
        onDownloadError?.(
          error instanceof Error ? error : new Error(errorMessage)
        )
      } finally {
        setIsLoading(false)
      }
    }

    void fetchFiles()
  }, [attachedFileGroupId, onDownloadError])

  // 실제 표시할 파일 목록 결정
  const displayFiles = attachedFileGroupId ? fetchedFiles : files

  // 로딩 중
  if (isLoading) {
    return (
      <div className='py-4 text-center text-sm text-gray-500'>
        파일 목록을 불러오는 중...
      </div>
    )
  }

  // 에러 발생
  if (errorMsg) {
    return (
      <div className='py-4 text-center text-sm text-red-500'>
        {errorMsg}
      </div>
    )
  }

  if (displayFiles.length === 0) {
    return (
      <div className='py-4 text-center text-sm text-gray-500'>
        첨부된 파일이 없습니다.
      </div>
    )
  }

  return (
    <div className='space-y-2'>
      {displayFiles.map((file, index) => (
        <div
          className='flex items-center justify-between gap-x-[8px] rounded border border-gray-200 p-2'
          key={file.attachedFileId?.toString() || index}
        >
          <div className='flex min-w-0 flex-1 items-center gap-x-[8px]'>
            <IconFile className='flex-shrink-0' size={16} />
            <div className='min-w-0 flex-1'>
              <p className='truncate text-sm font-medium'>{file.orgFileName}</p>
              <div className='flex gap-x-3 text-xs text-gray-500'>
                {showFileSize && file.fileSize && (
                  <span>{formatFileSize(file.fileSize)}</span>
                )}
                {showUploadInfo && file.createDtime && (
                  <span>{new Date(file.createDtime).toLocaleDateString()}</span>
                )}
                {showUploadInfo && file.creator && <span>{file.creator}</span>}
              </div>
            </div>
          </div>
          <div className='flex gap-x-2'>
            <Button
              className='flex-shrink-0 !p-[5px]'
              disabled={downloadingId === file.attachedFileId}
              loading={downloadingId === file.attachedFileId}
              severity='info'
              type='button'
              outlined
              onClick={() => handleDownload(file)}
            >
              <IconDownload size={14} />
            </Button>
            {editable && (
              <Button
                className='flex-shrink-0 !p-[5px]'
                disabled={deletingId === file.attachedFileId}
                loading={deletingId === file.attachedFileId}
                severity='danger'
                type='button'
                outlined
                onClick={() => handleDelete(file)}
              >
                <IconClose size={14} width={2} />
              </Button>
            )}
          </div>
        </div>
      ))}
    </div>
  )
}

export default FormFileUploadList
