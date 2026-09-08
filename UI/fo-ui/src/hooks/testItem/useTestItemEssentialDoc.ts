import { useState, useEffect } from 'react'
import { useApi } from '@/hooks/shared/api/useApi'
import testItemEssentialDocService from '@/core/services/testItemEssentialDoc.service'
import attachmentService from '@/core/services/attachment.service'
import type { TestItemEssentialDocDto } from '@/core/dto/testItemEssentialDoc.dto'

const triggerDownload = (blob: Blob, filename: string) => {
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  URL.revokeObjectURL(url)
}

export function useTestItemEssentialDoc(tstCd: string | null) {
  const [docs, setDocs] = useState<TestItemEssentialDocDto[]>([])
  const [isLoading, setIsLoading] = useState(false)

  const { callApi: fetchDocs } = useApi<string, TestItemEssentialDocDto[]>({
    api: testItemEssentialDocService.getByTestCd,
    onSuccess: (data) => setDocs(data ?? []),
    onError: () => setDocs([]),
    onComplete: () => setIsLoading(false),
  })

  useEffect(() => {
    if (!tstCd) {
      setDocs([])
      setIsLoading(false)
      return
    }
    setIsLoading(true)
    fetchDocs(tstCd)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tstCd])

  const handleDownload = async (doc: TestItemEssentialDocDto, language: string) => {
    const isEn = language === 'en'
    const groupId = isEn ? (doc.docEngFileId ?? doc.docFileId) : doc.docFileId
    const filename = isEn ? (doc.docEngNm ?? doc.docNm) : doc.docNm
    if (!groupId) return
    try {
      const response = await attachmentService.downloadByGroupId(groupId)
      triggerDownload(response.data, filename)
    } catch {
      // silently ignore download errors
    }
  }

  const handleDownloadAll = async (language: string) => {
    for (const doc of docs) {
      await handleDownload(doc, language)
    }
  }

  return { docs, handleDownload, handleDownloadAll, isLoading }
}
