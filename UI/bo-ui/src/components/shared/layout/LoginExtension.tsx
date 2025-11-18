import authService from '@/core/services/shared/auth.service'
import { IconClock } from '@components/shared/icons'
import useApi from '@hooks/shared/api/useApi'
import useAuthorization from '@hooks/shared/useAuthorization'
import { useAuthUserStore } from '@store/useAuthUserStore'
import { useMenuStore } from '@/store/useMenuStore'
import { getMessages } from '@utils/shared/common.utils'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { useInterval } from 'primereact/hooks'
import React, { useCallback, useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'

function LoginExtension() {
  const SESS_ITEM_NAME = 'timeLeftToken'

  const extensionModeTime: number = Number(
    import.meta.env.VITE_SESSION_WARNING_TIME
  )

  const navigate = useNavigate()
  // 초기 시간을 초 단위로 설정 (24시간 29분 59초를 초로 변환)

  const isExtensionMode = useRef<boolean>(false)

  // 연장모드 활성화 시간을 초 단위로 설정 (5분 1초를 초로 변환)
  const initExpirationTime = (timeLeft: number) => {
    expirationTime.current = dayjs().add(timeLeft ?? 0, 'second')
    sessionStorage.setItem(SESS_ITEM_NAME, expirationTime.current.toJSON())
    setLoginTimeLimit(timeLeft)
  }

  const { callApi: loadTokenTimeLeft } = useApi<void, number>({
    api: authService.getTokenTimeLeft,
    onSuccess: initExpirationTime,
  })

  const { callApi: refreshToken } = useApi<void, number>({
    api: authService.refreshToken,
    onSuccess: initExpirationTime,
    onError: err => {
      const msg = `로그인 연장이 실패하였습니다. ${getMessages(err)}`
      alert({ msg })
    },
  })

  // 만료시간
  const expirationTime = useRef<dayjs.Dayjs | undefined>(undefined)

  const setAuthEmployee = useAuthUserStore(
    (state: { setAuthEmployee: any }) => state.setAuthEmployee
  )
  const resetMenu = useMenuStore(state => state.resetMenu)

  // 만료시간까지 남은 시간 - 초 단위
  const [loginTimeLimit, setLoginTimeLimit] = useState<number | null>(() => {
    if (sessionStorage.getItem(SESS_ITEM_NAME)) {
      expirationTime.current = dayjs(sessionStorage.getItem(SESS_ITEM_NAME))
      return expirationTime.current?.diff(dayjs(), 'seconds') ?? null // sessionStorage에 설정된 refresh token 만료 시간과 현재 시간 사이에 남은 시간 초 단위로 계산
    }
    return null
  })

  const { callApi: fetchLogout } = useApi<void, void>({
    api: authService.logout,
    onComplete: () => {
      // setAuthEmployee(undefined)
      // sessionStorage.removeItem(SESS_ITEM_NAME)
      // navigate('/login')
    },
  })

  useEffect(() => {
    if (loginTimeLimit === null) {
      loadTokenTimeLeft()
    }
  }, [])

  useInterval(
    () => {
      setLoginTimeLimit(prevTime => {
        if (prevTime === null) return null

        const timeLeft =
          expirationTime.current?.diff(dayjs(), 'seconds') ?? prevTime - 1
        isExtensionMode.current = extensionModeTime > timeLeft && timeLeft > 0
        return timeLeft
      })
    },
    1000,
    loginTimeLimit === null || loginTimeLimit >= 0 // sessionStorage에 값이 없어 null 인 경우(새탭, 새창)는 api 호출 후 값이 설정되므로 useInterval이 중지되지 않도록 true 처리
  )

  // 초를 시, 분, 초로 변환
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

  const handleLoginTimeLimitChange = () => {
    refreshToken()
  }

  const handleLogout = useCallback(async () => {
    setAuthEmployee(undefined)
    sessionStorage.removeItem(SESS_ITEM_NAME)
    // 로그아웃 시 메뉴 데이터 초기화
    resetMenu()
    navigate('/login')
    await fetchLogout()
  }, [resetMenu, fetchLogout, navigate, setAuthEmployee])

  useEffect(() => {
    if (loginTimeLimit !== null && loginTimeLimit < 0) {
      // Dialog.openDialog({ msg: '장시간 미사용으로 자동 로그아웃되었습니다.\n다시 로그인하시기 바랍니다.' })
      alert(
        '장시간 미사용으로 자동 로그아웃되었습니다.\n다시 로그인하시기 바랍니다.'
      )
      handleLogout()
    }
  }, [loginTimeLimit])

  return (
    <div className='flex h-full items-center justify-center'>
      <IconClock
        className='mr-[2px] h-[16px] w-[16px] text-gray-900'
        size={16}
      />
      {/* 평상시 텍스트 색상 : text-gray-800, 연장알림 텍스트 색상 : text-error-200   */}
      <div
        className={`mr-8 w-[60px] ${isExtensionMode.current ? 'text-error-200' : 'text-gray-900'}`}
      >
        {loginTimeLimit !== null
          ? convertSecToTimer(loginTimeLimit)
          : '로딩 중..'}
      </div>
      <Button
        className='mr-[4px]'
        disabled={!isExtensionMode.current}
        size='small'
        onClick={handleLoginTimeLimitChange}
      >
        연장
      </Button>
      <Button
        color='darkgray'
        severity='danger'
        size='small'
        outlined
        onClick={handleLogout}
      >
        로그아웃
      </Button>
    </div>
  )
}

export default LoginExtension
