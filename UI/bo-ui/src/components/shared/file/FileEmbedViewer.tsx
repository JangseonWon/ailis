import attachFileService from '@/core/services/shared/attachFile.service'
import { renderAsync } from 'docx-preview'
import React, { useEffect, useRef, useState } from 'react'

export interface FileEmbedViewerProps {
  /**
   * 첨부파일 그룹 ID
   * - 그룹 ID로 파일 목록을 조회한 후 첫 번째 파일을 표시
   * - fileGroupId와 fileId 둘 다 있으면 fileGroupId를 우선 사용
   */
  fileGroupId?: string
  /**
   * 파일 ID (첨부파일 ID)
   * - 파일 ID로 직접 다운로드
   * - fileGroupId가 없을 때만 사용됨
   */
  fileId?: string
  /**
   * MIME 타입 (기본값: 'application/pdf')
   */
  type?: string
  /**
   * 높이 (기본값: '100%')
   */
  height?: string
  /**
   * 너비 (기본값: '100%')
   */
  width?: string
  /**
   * 추가 CSS 클래스
   */
  className?: string
  /**
   * 파일이 없을 때 표시할 메시지
   */
  emptyMessage?: string
  /**
   * PDF 옵션 (예: #navpanes=0, #page=2)
   */
  pdfOptions?: string
}

/**
 * 첨부파일을 표시하는 컴포넌트
 * - fileGroupId로 파일 목록 조회 후 첫 번째 파일 다운로드
 * - 또는 fileId로 직접 파일 다운로드
 * - .docx 파일: docx-preview 라이브러리로 렌더링
 * - 기타 파일: Blob URL로 변환하여 embed 태그에 표시 (PDF, 이미지 등)
 * - 컴포넌트 언마운트 시 자동으로 Blob URL 해제
 */
const FileEmbedViewer: React.FC<FileEmbedViewerProps> = ({
  fileGroupId,
  fileId,
  type = 'application/pdf',
  height = '100%',
  width = '100%',
  className = '',
  emptyMessage = '파일이 없습니다.',
  pdfOptions = '#navpanes=0',
}) => {
  const [blobUrl, setBlobUrl] = useState<string | null>(null)
  const [blobData, setBlobData] = useState<Blob | null>(null)
  const [fileType, setFileType] = useState<string>(type)
  const [loading, setLoading] = useState<boolean>(false)
  const [error, setError] = useState<string | null>(null)
  const blobUrlRef = useRef<string | null>(null)
  const docxContainerRef = useRef<HTMLDivElement>(null)

  useEffect(() => {
    // fileGroupId와 fileId 둘 다 없으면 초기화
    if (!fileGroupId && !fileId) {
      setBlobUrl(null)
      setBlobData(null)
      setLoading(false)
      setError(null)
      return
    }

    let isMounted = true

    const fetchFile = async () => {
      try {
        setLoading(true)
        setError(null)

        let targetFileId: string
        let targetFileType: string | undefined

        // 1. fileGroupId가 있으면 그룹에서 첫 번째 파일 조회
        if (fileGroupId) {
          const filesResponse =
            await attachFileService.getFilesByGroupId(fileGroupId)
          const files = filesResponse.data

          if (!files || files.length === 0) {
            if (isMounted) {
              setError('그룹에 파일이 없습니다.')
              setLoading(false)
            }
            return
          }

          // PDF 우선, 없으면 첫 번째 파일 사용
          const pdfFile = files.find(f => f.mimeType === 'application/pdf')
          const targetFile = pdfFile ?? files[0]
          targetFileId = targetFile.attachedFileId
          targetFileType = targetFile.mimeType
        }
        // 2. fileId가 있으면 직접 사용
        else if (fileId) {
          targetFileId = fileId
          targetFileType = type
        } else {
          return
        }

        // 파일 다운로드
        const response = await attachFileService.downloadFile(targetFileId)
        const originalBlob = response.data

        if (isMounted) {
          // 실제 파일 타입 결정 (서버에서 받은 타입 또는 props의 타입)
          const actualFileType = targetFileType || type
          setFileType(actualFileType)

          // Blob URL 생성 시 명시적으로 MIME type 지정
          const blob = new Blob([originalBlob], { type: actualFileType })

          // .docx 파일인 경우 Blob 데이터 저장
          const isDocx =
            actualFileType ===
              'application/vnd.openxmlformats-officedocument.wordprocessingml.document' ||
            actualFileType === 'application/msword'

          if (isDocx) {
            setBlobData(blob)
            setBlobUrl(null)
          } else {
            // 일반 파일은 Blob URL 생성
            const url = URL.createObjectURL(blob)

            // PDF 옵션이 있으면 추가
            const finalUrl =
              actualFileType === 'application/pdf' && pdfOptions
                ? `${url}${pdfOptions}`
                : url

            // 이전 URL 해제
            if (blobUrlRef.current) {
              URL.revokeObjectURL(blobUrlRef.current)
            }

            // 새 URL 저장
            blobUrlRef.current = finalUrl
            setBlobUrl(finalUrl)
            setBlobData(null)
          }
        }
      } catch (err) {
        if (isMounted) {
          console.error('파일 로드 실패:', err)
          setError('파일을 불러오는 중 오류가 발생했습니다.')
        }
      } finally {
        if (isMounted) {
          setLoading(false)
        }
      }
    }

    fetchFile()

    // Cleanup: isMounted만 false로 설정
    return () => {
      isMounted = false
    }
  }, [fileGroupId, fileId, type, pdfOptions])

  // .docx 파일 렌더링
  useEffect(() => {
    if (!blobData || !docxContainerRef.current) {
      return
    }

    const renderDocx = async () => {
      try {
        if (docxContainerRef.current) {
          // 기존 내용 초기화
          docxContainerRef.current.innerHTML = ''

          await renderAsync(blobData, docxContainerRef.current, undefined, {
            className: 'docx-preview-container',
            inWrapper: true,
            ignoreWidth: false,
            ignoreHeight: false,
            ignoreFonts: false,
            breakPages: true,
            debug: false,
          })

        }
      } catch (err) {
        console.error('[FileEmbedViewer] .docx 렌더링 실패:', err)
        setError('.docx 파일을 렌더링하는 중 오류가 발생했습니다.')
      }
    }

    renderDocx()
  }, [blobData])

  // 컴포넌트 언마운트 시 Blob URL 해제
  useEffect(() => {
    return () => {
      if (blobUrlRef.current) {
        URL.revokeObjectURL(blobUrlRef.current)
      }
    }
  }, [])

  // 파일이 없을 때
  if (!fileGroupId && !fileId) {
    return (
      <div
        className={`flex items-center justify-center bg-gray-50 ${className}`}
        style={{ height, width }}
      >
        <p className='text-gray-400'>{emptyMessage}</p>
      </div>
    )
  }

  // 로딩 중
  if (loading) {
    return (
      <div
        className={`flex items-center justify-center bg-gray-50 ${className}`}
        style={{ height, width }}
      >
        <div className='flex flex-col items-center gap-2'>
          <i className='pi pi-spin pi-spinner text-3xl text-blue-500' />
          <p className='text-gray-600'>파일 불러오는 중...</p>
        </div>
      </div>
    )
  }

  // 에러 발생
  if (error) {
    return (
      <div
        className={`flex items-center justify-center bg-red-50 ${className}`}
        style={{ height, width }}
      >
        <div className='flex flex-col items-center gap-2'>
          <i className='pi pi-exclamation-triangle text-3xl text-red-500' />
          <p className='text-red-600'>{error}</p>
        </div>
      </div>
    )
  }

  // .docx 파일 표시
  const isDocx =
    fileType ===
      'application/vnd.openxmlformats-officedocument.wordprocessingml.document' ||
    fileType === 'application/msword'

  if (isDocx && blobData) {
    return (
      <div
        ref={docxContainerRef}
        className={`docx-viewer-wrapper overflow-auto bg-white ${className}`}
        style={{ height, width }}
      />
    )
  }

  // 일반 파일 표시 (PDF, 이미지 등)
  return (
    <embed
      key={blobUrl || 'empty'}
      className={className}
      height={height}
      src={blobUrl || ''}
      type={fileType}
      width={width}
    />
  )
}

export default FileEmbedViewer
