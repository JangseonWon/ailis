import authService from '@/core/services/auth.service'
import { DialogType } from '@/core/enums/common.enums'
import useDialog from '@/hooks/shared/useDialog'
import { useAuthStore } from '@/store/useAuthStore'
import dayjs from 'dayjs'
import { confirmDialog } from 'primereact/confirmdialog'
import { useInterval } from 'primereact/hooks'
import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'

const SESS_ITEM_NAME = 'timeLeftToken'
const WARNING_THRESHOLD = 15

export default function LoginExtension() {
  const { t } = useTranslation('component/LoginExtension')
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const extensionModeTime: number = Number(import.meta.env.VITE_SESSION_WARNING_TIME)

  const isExtensionMode = useRef<boolean>(false)
  const expirationTime = useRef<dayjs.Dayjs | undefined>(undefined)
  const hasShownWarning = useRef<boolean>(false)
  const confirmDialogRef = useRef<{ hide: () => void } | null>(null)
  const clearUser = useAuthStore((state) => state.clearUser)
  const navigate = useNavigate()

  const initExpirationTime = (timeLeft: number) => {
    expirationTime.current = dayjs().add(timeLeft ?? 0, 'second')
    sessionStorage.setItem(SESS_ITEM_NAME, expirationTime.current.toJSON())
    hasShownWarning.current = false
    setLoginTimeLimit(timeLeft)
  }

  const [loginTimeLimit, setLoginTimeLimit] = useState<number | null>(() => {
    if (sessionStorage.getItem(SESS_ITEM_NAME)) {
      expirationTime.current = dayjs(sessionStorage.getItem(SESS_ITEM_NAME))
      return expirationTime.current?.diff(dayjs(), 'seconds') ?? null
    }
    return null
  })

  useEffect(() => {
    authService
      .getTokenTimeLeft()
      .then(({ data }) => initExpirationTime(data))
      .catch(() => {
        // 401은 axios 인터셉터(handleSessionExpired)가 전역으로 처리하므로 여기서는 아무것도 하지 않는다.
      })
  }, [])

  useInterval(
    () => {
      setLoginTimeLimit((prevTime) => {
        if (prevTime === null) return null
        const timeLeft = expirationTime.current?.diff(dayjs(), 'seconds') ?? prevTime - 1
        isExtensionMode.current = extensionModeTime > timeLeft && timeLeft > 0
        return timeLeft
      })
    },
    1000,
    loginTimeLimit === null || loginTimeLimit >= 0,
  )

  useEffect(() => {
    if (loginTimeLimit === null) return

    if (loginTimeLimit > WARNING_THRESHOLD) {
      hasShownWarning.current = false
      return
    }

    if (loginTimeLimit > 0 && !hasShownWarning.current) {
      hasShownWarning.current = true
      confirmDialogRef.current = confirmDialog({
        header: t('warningHeader'),
        message: t('warningMsg'),
        acceptLabel: t('extend'),
        rejectLabel: t('close'),
        icon: 'pi pi-exclamation-triangle',
        accept: handleExtend,
      })
    }
  }, [loginTimeLimit])

  useEffect(() => {
    if (loginTimeLimit !== null && loginTimeLimit < 0) {
      confirmDialogRef.current?.hide()
      sessionStorage.removeItem(SESS_ITEM_NAME)
      clearUser()
      openAlert(t('autoLogoutHeader'), t('autoLogoutMsg'), t('confirm'), () => navigate('/'))
    }
  }, [loginTimeLimit])

  const convertSecToTimer = (seconds: number): string => {
    if (seconds > 0) {
      const h = Math.floor(seconds / 3600)
        .toString()
        .padStart(2, '0')
      const m = Math.floor((seconds % 3600) / 60)
        .toString()
        .padStart(2, '0')
      const s = (seconds % 60).toString().padStart(2, '0')
      return `${h}:${m}:${s}`
    }
    return '00:00:00'
  }

  const handleExtend = () => {
    authService
      .refreshToken()
      .then(({ data }) => initExpirationTime(data))
      .catch((err) => {
        if (err?.response?.status === 401) {
          // interceptor에서 clearUser() 및 alert 처리됨 - sessionStorage만 정리
          sessionStorage.removeItem(SESS_ITEM_NAME)
        } else {
          openAlert(t('extendFailHeader'), t('extendFailMsg'))
        }
      })
  }

  return (
    <div className='flex items-center justify-between gap-x-2 border-b border-gray-110 pb-2.5'>
      <div
        className={`flex items-center gap-x-1 text-[13px] ${isExtensionMode.current ? 'text-red-500' : 'text-gray-600'}`}
      >
        <i className='pi pi-clock' />
        <span>{loginTimeLimit !== null ? convertSecToTimer(loginTimeLimit) : t('loading')}</span>
      </div>
      <button
        className='rounded border border-gray-100 px-2 py-1 text-[12px] disabled:cursor-not-allowed disabled:opacity-40'
        disabled={!isExtensionMode.current}
        type='button'
        onClick={handleExtend}
      >
        {t('extend')}
      </button>
    </div>
  )
}
