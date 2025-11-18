import { LoginExtension } from '@/components'
import {
  IconBars,
  IconBell,
  IconChevronDown,
  IconCloseSmall,
} from '@components/shared/icons'
import useDevice from '@hooks/shared/useDevice'
import useLnb from '@hooks/shared/useLnb'
import { useAuthUserStore } from '@store/useAuthUserStore'
import { useNoticeStore } from '@store/useNoticeStore'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { Badge } from 'primereact/badge'
import React, { useEffect } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import imgLogo from '@assets/images/common/logo_header.png'

function Header() {
  const { pageHistory, pageHistoryDelete } = usePageHistoryStore()
  const { authEmployee } = useAuthUserStore()
  const { unreadCount, fetchUnreadCount } = useNoticeStore()

  const location = useLocation()
  const navigate = useNavigate()

  useEffect(() => {
    fetchUnreadCount()
  }, [authEmployee?.adminId, fetchUnreadCount])

  const historyDelete = (pathname: string | undefined) => {
    if (!pathname) return
    pageHistoryDelete(pathname)
  }

  const { isMobile } = useDevice()
  // const { showDrawer } = useDrawer()
  const { toggleLnb } = useLnb()

  return (
    <>
      {/* header s */}
      <header className='cn-header-wrap fixed inset-x-0 z-20 mx-auto flex max-h-[100px] items-center justify-between border-b border-layout-brd bg-white'>
        {/* headerLeft s */}
        <div className='flex h-full items-center xl:ml-4'>
          {/* hamberger Btn */}
          {isMobile ? (
            <button
              className='flex h-full w-[45px] cursor-pointer items-center justify-center text-xl'
              type='button'
              // onClick={() => showDrawer(DrawerType.LNB)}
            >
              <IconBars className='text-gray-900' />
              <span className='hidden'>Menu</span>
            </button>
          ) : (
            <>
              <button
                className='flex h-full cursor-pointer items-center justify-center text-xl'
                data-drawer-target='LnbBox'
                type='button'
                onClick={toggleLnb}
              >
                <IconBars className='text-gray-900' />
                <span className='hidden'>Menu</span>
              </button>
              <Link
                className='ml-[10px] flex min-w-[160px] justify-center transition-all duration-300'
                to='/'
              >
                <img
                  alt='logoImg'
                  className='h-auto max-w-full'
                  src={imgLogo}
                />
              </Link>
            </>
          )}
          {/* // hamberger Btn */}
        </div>
        {/* headerLeft e */}

        {/* headerCenter s */}
        <div className='hidden space-x-[16px] 2xl:flex'>
          {pageHistory.map(v => (
            <div
              className={`${location.pathname === v.pathname ? 'border-gray-550' : 'border-gray-250'} flex items-center justify-between rounded-full border py-[4px] pl-[14px] pr-[8px] hover:bg-gray-100`}
              key={v.pathname}
            >
              <button
                onClick={e => {
                  e.stopPropagation()
                  navigate(`${v.pathname}`)
                }}
              >
                <span
                  className={`mr-[20px] ${location.pathname === v.pathname ? 'text-gray-900' : 'text-gray-600'}`}
                >
                  {v.pageTitle}
                </span>
              </button>
              <button
                onClick={e => {
                  e.stopPropagation()
                  historyDelete(v.pathname)
                }}
              >
                <IconCloseSmall
                  className='h-[16px] w-[16px] text-gray-500 hover:text-gray-700'
                  size={16}
                />
                <span className='hidden'>닫기버튼</span>
              </button>
            </div>
          ))}
        </div>
        {/* headerCenter e */}

        {/* headerRight s */}
        <ul className='flex h-full items-center divide-x divide-layout-brd border-layout-brd xl:border-l'>
          {/* 로그인연장 s */}
          <li className='relative h-full px-[14px]'>
            <LoginExtension />
          </li>
          {/* 로그인연장 e */}

          {/* 알림 s */}
          <li className='relative hidden h-full xl:block'>
            <div className='flex h-full items-center'>
              <button
                className='flex h-full items-center px-[14px]'
                type='button'
                onClick={() => navigate(`/common/Notice`)}
              >
                <IconBell className='text-gray-900' />
                <Badge size='large' value={unreadCount} />
              </button>
            </div>
          </li>
          {/* 알림 e */}

          {/* user s */}
          <li className='relative hidden h-full pl-[14px] pr-[18px] xl:block'>
            <div className='flex h-full items-center justify-between gap-1'>
              <div className='flex h-full items-center'>
                <div className='flex items-center'>
                  <p className='mr-6 text-start font-normal text-gray-950'>
                    <span className='font-bold'>홍길동</span>님
                  </p>
                </div>
                <IconChevronDown className='text-gray-800' />
              </div>
            </div>
          </li>
          {/* user e */}
        </ul>
        {/* headerRight e */}
      </header>
      {/* header e */}
    </>
  )
}

export default Header
