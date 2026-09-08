import { DialogType } from '@/core/enums/common.enums'
import useDialog from '@/hooks/shared/useDialog'
import { useTranslation } from 'react-i18next'

export default function Footer() {
  const { t } = useTranslation('component/Footer')
  const { t: tPrivacy } = useTranslation('policy/privacy')
  const { t: tEmailPolicy } = useTranslation('policy/emailPolicy')
  const { openDialog } = useDialog(DialogType.PolicyDlg)

  const handlePrivacyClick = () => {
    openDialog({ data: { header: tPrivacy('title'), content: tPrivacy('content') } })
  }

  const handleEmailPolicyClick = () => {
    openDialog({ data: { header: tEmailPolicy('title'), content: tEmailPolicy('content') } })
  }

  return (
    <footer className='bg-gray-40 py-4'>
      <div className='mx-auto max-w-[1440px]'>
        {/* 상단 영역 */}
        <address className='not-italic'>
          <div className='flex justify-between'>
            {/* 회사정보 영역 */}
            <p className='flex gap-x-4 text-sm font-normal text-gray-140'>
              <span>{t('address')}</span>
              <span>{t('tel')}</span>
              <span>{t('fax')}</span>
            </p>
            {/* 우측 영역 */}
            <nav>
              <ul className='flex items-center gap-2 text-xs'>
                <li>
                  <button
                    className='font-semibold text-gray-130 transition'
                    type='button'
                    onClick={handlePrivacyClick}
                  >
                    {t('privacy')}
                  </button>
                </li>
                <li className='h-[8px] w-[1px] bg-[#D9D9D9]' />
                <li>
                  <button
                    className='font-normal text-gray-100 transition'
                    type='button'
                    onClick={handleEmailPolicyClick}
                  >
                    {t('emailPolicy')}
                  </button>
                </li>
              </ul>
            </nav>
          </div>
        </address>
        {/* 하단 Copyright 영역 */}
        <p className='mt-2 text-xs font-normal text-gray-100'>{t('copyright')}</p>
      </div>
    </footer>
  )
}
