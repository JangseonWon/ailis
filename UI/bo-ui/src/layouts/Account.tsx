import { useGlobalStore } from '@store/useGlobalStore'
import React, { useEffect } from 'react'
import { Outlet } from 'react-router-dom'
import imgLogo from '@assets/images/common/logo_header.png'

function LayoutAccount() {
  useEffect(() => {
    // 로그인 화면 진입 시 이전 세션에서 남아있을 수 있는 다이얼로그 마스크와
    // body 스크롤 잠금을 초기화합니다.
    useGlobalStore.getState().closeAllDialogs()
    document.body.classList.remove('p-overflow-hidden')
    document.body.style.removeProperty('overflow')
  }, [])
  return (
    <div className='cn-wrapper flex min-h-[100vh] flex-col'>
      <header className='border-b border-gray-250'>
        <div className='mx-auto w-[1024px] px-8 py-[12.5px]'>
          <img alt='로고' className='inline-block' src={imgLogo} />
        </div>
      </header>
      <div className='flex-1 bg-layout-bg pb-16'>
        <div className='mx-auto w-[460px]'>
          {/* Outlet s */}
          <Outlet />
          {/* Outlet e */}
        </div>
      </div>
    </div>
  )
}

export default LayoutAccount
