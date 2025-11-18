import { IconClock } from '@components/icons'
import { Button } from 'primereact/button'
import React, { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'

function LoginExtension() {
  const navigate = useNavigate()
  // 초기 시간을 초 단위로 설정 (24시간 29분 59초를 초로 변환)
  // const initialTime: number = 24 * 3600 + 29 * 60 + 59
  const initialTime: number = 5 * 60 + 3 // toDev : 삭제 필요
  const [loginTimeLimit, setLoginTimeLimit] = useState<number>(initialTime)
  // 연장모드 활성화 시간을 초 단위로 설정 (5분 1초를 초로 변환)
  const extensionModeTime: number = 5 * 60 + 1
  const [isExtensionMode, setIsExtensionMode] = useState<boolean>(false)

  // 1초마다 시간 감소
  useEffect(() => {
    const timer = setInterval(() => {
      setLoginTimeLimit(prevTime => {
        if (prevTime >= extensionModeTime) {
          setIsExtensionMode(false)
        } else if (prevTime < extensionModeTime && prevTime > 0) {
          setIsExtensionMode(true)
        } else if (prevTime <= 0) {
          clearInterval(timer)
          setIsExtensionMode(false)
        }
        return prevTime > 0 ? prevTime - 1 : 0
      })
    }, 1000)

    // 컴포넌트가 언마운트될 때 타이머를 클리어
    return () => clearInterval(timer)
  }, [])

  // 초를 시, 분, 초로 변환
  const LoginTimer = (seconds: number): string => {
    const h = Math.floor(seconds / 3600)
      .toString()
      .padStart(2, '0')
    const m = Math.floor((seconds % 3600) / 60)
      .toString()
      .padStart(2, '0')
    const s = (seconds % 60).toString().padStart(2, '0')
    return `${h}:${m}:${s}`
  }

  const handleLoginTimeLimitChange = () => {
    setLoginTimeLimit(initialTime)
    setIsExtensionMode(false)
  }
  return (
    <div className='flex h-full items-center justify-center'>
      <IconClock
        className='mr-[2px] h-[16px] w-[16px] text-gray-900'
        size={16}
      />
      {/* 평상시 텍스트 색상 : text-gray-800, 연장알림 텍스트 색상 : text-error-200   */}
      <div
        className={`mr-8 w-[60px] ${isExtensionMode ? 'text-error-200' : 'text-gray-900'}`}
      >
        {LoginTimer(loginTimeLimit)}
      </div>
      <Button
        className='mr-[4px]'
        disabled={!isExtensionMode}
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
        onClick={() => navigate(`/login/Login`)}
      >
        로그아웃
      </Button>
    </div>
  )
}

export default LoginExtension
