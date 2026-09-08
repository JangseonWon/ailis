import attachmentService from '@/core/services/attachment.service'
import { useEffect, useState } from 'react'

interface NoticeImageProps {
  groupId?: string
  onClick?: () => void
  className?: string
}

// 대표이미지 그룹ID로 첫 번째 첨부파일을 조회해 인라인 이미지로 보여준다. 공지 팝업(NoticePopupCarousel)과
// 공지 상세(NoticeDetail)에서 공통으로 사용한다.
export default function NoticeImage({ groupId, onClick, className = 'h-[420px] w-full object-contain' }: NoticeImageProps) {
  const [src, setSrc] = useState<string | null>(null)

  useEffect(() => {
    if (!groupId) {
      setSrc(null)
      return
    }
    let objectUrl: string | null = null
    let cancelled = false

    const load = async () => {
      try {
        const { data: files } = await attachmentService.getByGroupId(groupId)
        const first = files?.[0]
        if (!first || cancelled) return
        const { data: blob } = await attachmentService.getImage(first.attachedFileId)
        if (cancelled) return
        objectUrl = URL.createObjectURL(blob)
        setSrc(objectUrl)
      } catch {
        if (!cancelled) setSrc(null)
      }
    }
    load()

    return () => {
      cancelled = true
      if (objectUrl) URL.revokeObjectURL(objectUrl)
    }
  }, [groupId])

  if (!groupId) return null
  if (!src) return <div className={`bg-gray-140 ${className}`} />

  const img = <img alt='' className={className} src={src} />
  if (!onClick) return img

  return (
    <button className='block w-full cursor-pointer' type='button' onClick={onClick}>
      {img}
    </button>
  )
}
