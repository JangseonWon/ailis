import { useAiAssistantStore } from '@/store/useAiAssistantStore'
import { useTranslation } from 'react-i18next'

export default function AiAssistantFab() {
  const { t } = useTranslation('component/AiAssistantPanel')
  const { isOpen, toggle } = useAiAssistantStore()

  if (isOpen) return null

  return (
    <button
      aria-label={t('fab.ariaLabel')}
      className='fixed bottom-6 right-6 z-50 flex h-14 w-14 items-center justify-center rounded-full bg-[#00609F] shadow-lg transition-all duration-200 hover:scale-105 hover:bg-[#004f82]'
      type='button'
      onClick={toggle}
    >
      <i className='pi pi-comment text-[20px] text-white' />
    </button>
  )
}
