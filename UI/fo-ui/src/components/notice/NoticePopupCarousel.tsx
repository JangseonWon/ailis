import type { Notice } from '@/core/dto/notice.dto'
import NoticeImage from './NoticeImage'
import { Checkbox } from 'primereact/checkbox'
import { Dialog } from 'primereact/dialog'
import { useEffect, useState } from 'react'
import { useTranslation } from 'react-i18next'

interface NoticePopupCarouselProps {
  visible: boolean
  notices: Notice[]
  onClose: (dontShowAgain: boolean) => void
  onSelectNotice: (notiId: number) => void
}

export default function NoticePopupCarousel({
  visible,
  notices,
  onClose,
  onSelectNotice,
}: NoticePopupCarouselProps) {
  const { t } = useTranslation('component/NoticePopupCarousel')
  const [activeIndex, setActiveIndex] = useState(0)
  const [dontShowAgain, setDontShowAgain] = useState(false)

  useEffect(() => {
    if (visible) {
      setActiveIndex(0)
      setDontShowAgain(false)
    }
  }, [visible])

  if (!visible || notices.length === 0) return null

  const current = notices[Math.min(activeIndex, notices.length - 1)]

  const goPrev = () => setActiveIndex((i) => (i === 0 ? notices.length - 1 : i - 1))
  const goNext = () => setActiveIndex((i) => (i === notices.length - 1 ? 0 : i + 1))

  return (
    <Dialog
      blockScroll
      draggable={false}
      showHeader={false}
      style={{ width: '560px' }}
      visible={visible}
      pt={{
        content: { className: '!rounded-lg !p-0 overflow-hidden' },
      }}
      onHide={() => onClose(dontShowAgain)}
    >
      <div className='relative'>
        <button
          aria-label={t('close')}
          className='absolute right-3 top-3 z-10 flex h-8 w-8 items-center justify-center rounded-full bg-white text-gray-600 shadow-md transition-colors hover:bg-gray-100'
          type='button'
          onClick={() => onClose(dontShowAgain)}
        >
          <i className='pi pi-times text-base' />
        </button>

        <NoticeImage groupId={current.rprsImgFileGrupId} onClick={() => onSelectNotice(current.notiId)} />

        <div className='px-5 pb-5 pt-4'>
          {notices.length > 1 && (
            <div className='mb-3 flex items-center justify-center gap-4'>
              <button
                aria-label={t('prev')}
                className='flex h-7 w-7 items-center justify-center rounded-full text-gray-500 transition-colors hover:bg-gray-100 hover:text-gray-700'
                type='button'
                onClick={goPrev}
              >
                <i className='pi pi-chevron-left text-sm' />
              </button>
              <div className='flex items-center gap-2'>
                {notices.map((n, idx) => (
                  <span
                    key={n.notiId}
                    className={`h-2 w-2 rounded-full transition-colors ${idx === activeIndex ? 'bg-gray-700' : 'bg-gray-300'}`}
                  />
                ))}
              </div>
              <button
                aria-label={t('next')}
                className='flex h-7 w-7 items-center justify-center rounded-full text-gray-500 transition-colors hover:bg-gray-100 hover:text-gray-700'
                type='button'
                onClick={goNext}
              >
                <i className='pi pi-chevron-right text-sm' />
              </button>
            </div>
          )}

          <div className='flex items-center justify-center gap-2 border-t border-gray-110 pt-3'>
            <Checkbox
              checked={dontShowAgain}
              inputId='notice-popup-dont-show-again'
              onChange={(e) => setDontShowAgain(!!e.checked)}
            />
            <label className='cursor-pointer text-sm text-gray-600' htmlFor='notice-popup-dont-show-again'>
              {t('dontShowAgain')}
            </label>
          </div>
        </div>
      </div>
    </Dialog>
  )
}
