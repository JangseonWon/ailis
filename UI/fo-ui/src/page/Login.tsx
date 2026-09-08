import imgLogo from '@/assets/images/logo_login.png'
import imgLogoEN from '@/assets/images/logo_en.png'
import NoticePopupCarousel from '@/components/notice/NoticePopupCarousel'
import { DialogType } from '@/core/enums/common.enums'
import type { Notice } from '@/core/dto/notice.dto'
import authService from '@/core/services/auth.service'
import noticeService from '@/core/services/notice.service'
import useDialog from '@/hooks/shared/useDialog'
import { useAuthStore } from '@/store/useAuthStore'
import { dismissNotices, isNoticeDismissed } from '@/utils/noticePopup.util'
import { Button } from 'primereact/button'
import { Checkbox } from 'primereact/checkbox'
import { InputText } from 'primereact/inputtext'
import dayjs from 'dayjs'
import { useEffect, useState } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'

interface IconProps {
  size?: number
  className?: string
  strokeWidth?: number
}

function IconUser({ size = 20, className, strokeWidth = 2 }: IconProps) {
  return (
    <svg
      aria-hidden='true'
      className={className || ''}
      fill='none'
      height={`${size}px`}
      viewBox='0 0 24 24'
      width={`${size}px`}
      xmlns='http://www.w3.org/2000/svg'
    >
      <path
        d='M7 17v1a1 1 0 0 0 1 1h8a1 1 0 0 0 1-1v-1a3 3 0 0 0-3-3h-4a3 3 0 0 0-3 3Zm8-9a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z'
        stroke='currentColor'
        strokeWidth={strokeWidth}
      />
    </svg>
  )
}

function IconLock({ size = 20, className, strokeWidth = 2 }: IconProps) {
  return (
    <svg
      aria-hidden='true'
      className={className || ''}
      fill='none'
      height={`${size}px`}
      viewBox='0 0 24 24'
      width={`${size}px`}
      xmlns='http://www.w3.org/2000/svg'
    >
      <path
        d='M12 14v3m-3-6V7a3 3 0 1 1 6 0v4m-8 0h10a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1Z'
        stroke='currentColor'
        strokeLinecap='round'
        strokeLinejoin='round'
        strokeWidth={strokeWidth}
      />
    </svg>
  )
}

export default function Login() {
  const { t, i18n } = useTranslation('component/LoginDlg')
  const navigate = useNavigate()
  const location = useLocation()
  const returnUrl = (location.state as { returnUrl?: string } | null)?.returnUrl ?? '/'

  const isLogin = useAuthStore((state) => state.isLogin)
  const setUser = useAuthStore((state) => state.setUser)
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const [userId, setUserId] = useState('')
  const [passwd, setPasswd] = useState('')
  const [checked, setChecked] = useState(false)
  const [isLoading, setIsLoading] = useState(false)
  const [userIdError, setUserIdError] = useState(false)
  const [passwdError, setPasswdError] = useState(false)

  const [guestNotices, setGuestNotices] = useState<Notice[]>([])
  const [showGuestPopup, setShowGuestPopup] = useState(false)

  // 이미 로그인된 상태로 로그인 화면에 직접 진입한 경우 즉시 원래 위치로 이동
  useEffect(() => {
    if (isLogin) {
      navigate(returnUrl, { replace: true })
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  useEffect(() => {
    const savedUserId = localStorage.getItem('savedUserId')
    if (savedUserId) {
      setUserId(savedUserId)
      setChecked(true)
    }
  }, [])

  // 비로그인 팝업: 로그인 화면 진입 시마다(다시 보지 않기 제외) 노출
  useEffect(() => {
    if (isLogin) return

    noticeService
      .getPopupNotices()
      .then(({ data }) => {
        const visible = data.filter((n) => !isNoticeDismissed(n.notiId))
        if (visible.length > 0) {
          setGuestNotices(visible)
          setShowGuestPopup(true)
        }
      })
      .catch(() => {})
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const handleCheckedChange = (value: boolean) => {
    setChecked(value)
    if (value) {
      localStorage.setItem('savedUserId', userId)
    } else {
      localStorage.removeItem('savedUserId')
    }
  }

  const goReturnUrl = () => navigate(returnUrl, { replace: true })

  const handleLogin = async () => {
    const hasUserIdError = !userId
    const hasPasswdError = !passwd
    setUserIdError(hasUserIdError)
    setPasswdError(hasPasswdError)
    if (hasUserIdError || hasPasswdError) return

    setIsLoading(true)
    try {
      const { data } = await authService.login({ userId, passwd })
      if (data.isSuccLogin) {
        const expirationTime = dayjs().add(data.timeLeftToken, 'second')
        sessionStorage.setItem('timeLeftToken', expirationTime.toJSON())
        setUser({
          userId: data.userId,
          custCd: data.custCd,
          custNm: data.custNm,
          loginNm: data.loginNm,
          frgnAcctYn: data.frgnAcctYn,
          natnCd: data.natnCd,
          useLangCd: data.useLangCd,
          crcyCd: data.crcyCd,
          spcmPickupMethodCd: data.spcmPickupMethodCd,
          reqPossTstLimitYn: data.reqPossTstLimitYn,
          excelReqProcCd: data.excelReqProcCd,
        })
        i18n.changeLanguage(data.frgnAcctYn ? 'en' : 'ko')

        // 로그인 직후 공지 팝업은 로그인 화면이 아니라 메인 화면(LayoutDefault)에서 띄운다.
        // 여기서는 플래그만 남기고 바로 이동한다 - MemberNoticePopup.tsx 참고.
        sessionStorage.setItem('showMemberNoticePopup', '1')
        goReturnUrl()
      } else {
        openAlert(t('loginFail'), data.msg)
      }
    } catch (error) {
      const serverMsg = (error as { response?: { data?: { msg?: string } } })?.response?.data?.msg
      openAlert(t('error'), serverMsg || t('loginError'))
    } finally {
      setIsLoading(false)
    }
  }

  const handleGuestPopupClose = (dontShowAgain: boolean) => {
    if (dontShowAgain) dismissNotices(guestNotices.map((n) => n.notiId))
    setShowGuestPopup(false)
  }

  const handleGuestSelectNotice = (notiId: number) => {
    window.open(`/NoticeDetail?notiId=${notiId}`, '_blank')
    setShowGuestPopup(false)
  }

  return (
    <div className='flex h-screen items-center justify-center'>
      <div className='cn-login-card w-[480px] space-y-[40px] rounded-lg border border-gray-300 bg-white p-[60px] text-center'>
        <img
          alt='logo'
          className='inline-block h-[50px] w-auto'
          src={i18n.language === 'en' ? imgLogoEN : imgLogo}
        />
        <form
          className='space-y-[20px]'
          onKeyDown={(e) => {
            if (e.key === 'Enter') {
              e.preventDefault()
              handleLogin()
            }
          }}
        >
          <div className='relative'>
            <InputText
              autoComplete='username'
              className='cn-login-input w-full'
              id='login-userId'
              placeholder={t('userIdPlaceholder')}
              size='large'
              value={userId}
              onChange={(e) => setUserId(e.target.value)}
            />
            <IconUser className='absolute left-[8px] top-[14px] text-gray-600' size={20} />
            {userIdError && (
              <p className='mt-[4px] text-left text-sm text-red-500'>{t('userIdRequired')}</p>
            )}
          </div>
          <div className='relative'>
            <InputText
              autoComplete='current-password'
              className='cn-login-input w-full'
              id='login-passwd'
              placeholder={t('passwordPlaceholder')}
              size='large'
              type='password'
              value={passwd}
              onChange={(e) => setPasswd(e.target.value)}
            />
            <IconLock className='absolute left-[8px] top-[14px] text-gray-600' size={20} />
            {passwdError && (
              <p className='mt-[4px] text-left text-sm text-red-500'>{t('passwordRequired')}</p>
            )}
          </div>
          <Button
            className='cn-login-button'
            disabled={isLoading}
            type='button'
            onClick={handleLogin}
          >
            {t('loginBtn')}
          </Button>
          <div className='flex'>
            <label className='cursor-pointer' htmlFor='login-saveId'>
              <Checkbox
                checked={checked}
                inputId='login-saveId'
                onChange={(e) => handleCheckedChange(e.checked ?? false)}
                pt={{
                  root: { className: '!w-[14px] !h-[14px] !align-middle' },
                  box: { className: '!w-[14px] !h-[14px] !rounded-sm' },
                  icon: { className: '!w-[10px] !h-[10px]' },
                }}
              />
              <span className='ml-2 text-[12px] font-bold text-gray-700'>{t('saveId')}</span>
            </label>
          </div>
        </form>
      </div>

      <NoticePopupCarousel
        notices={guestNotices}
        visible={showGuestPopup}
        onClose={handleGuestPopupClose}
        onSelectNotice={handleGuestSelectNotice}
      />
    </div>
  )
}
