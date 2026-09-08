import { LoginExtension } from '@/components'
import {
  IconBars,
  IconBell,
  IconChevronDown,
  IconCloseSmall,
} from '@components/shared/icons'
import useAuthorization from '@hooks/shared/useAuthorization'
import useDevice from '@hooks/shared/useDevice'
import useLnb from '@hooks/shared/useLnb'
import { useAuthUserStore } from '@store/useAuthUserStore'
import { useNoticeStore } from '@store/useNoticeStore'
import { buildPageDraftKey } from '@hooks/shared/usePageDraft'
import { usePageDraftStore } from '@store/usePageDraftStore'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { Badge } from 'primereact/badge'
import React, { useCallback, useEffect, useRef, useState } from 'react'
import { BsChevronLeft, BsChevronRight } from 'react-icons/bs'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import imgLogo from '@assets/images/common/logo_header.png'

function Header() {
  const { pageHistory, pageHistoryDelete } = usePageHistoryStore()
  const { clearDraft } = usePageDraftStore()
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
    clearDraft(buildPageDraftKey({ pathname }))
  }

  const tabScrollRef = useRef<HTMLDivElement>(null)
  const [canScrollLeft, setCanScrollLeft] = useState(false)
  const [canScrollRight, setCanScrollRight] = useState(false)

  const updateScrollState = useCallback(() => {
    const el = tabScrollRef.current
    if (!el) return
    setCanScrollLeft(el.scrollLeft > 0)
    setCanScrollRight(el.scrollLeft + el.clientWidth < el.scrollWidth - 1)
  }, [])

  useEffect(() => {
    requestAnimationFrame(updateScrollState)
  }, [pageHistory, updateScrollState])

  const { isMobile } = useDevice()
  // const { showDrawer } = useDrawer()
  const { isLnbExtend, toggleLnb } = useLnb()

  // 현재 페이지 제목. 본문의 PageTitle 행을 없애고 헤더 로고 옆에 표시한다.
  // (제목 한 줄이 본문 한 행을 통째로 차지하는 것이 아까워서 옮겼다)
  // 각 페이지가 mount 시 pageHistoryUpdate 로 등록한 값을 pathname 으로 찾는다.
  //
  // 히스토리에서 못 찾아도 제목을 유지해야 한다.
  // 탭의 X 는 히스토리 항목 삭제라서, 현재 페이지 탭을 지우면 원천이 사라진다.
  // 페이지는 mount 시에만 재등록하므로, 마지막으로 찾은 제목을 pathname 과 함께
  // 기억해 두고 같은 페이지에 머무는 동안은 그것을 쓴다.
  // (pathname 을 함께 비교하는 이유: 페이지 이동 직후 새 페이지가 아직 등록
  //  전인 찰나에 이전 페이지 제목이 잘못 보이는 것을 막는다)
  const lastTitleRef = useRef<{ pathname: string; title: string } | null>(null)
  const registeredTitle = pageHistory.find(
    v => v.pathname === location.pathname
  )?.pageTitle
  if (registeredTitle) {
    lastTitleRef.current = {
      pathname: location.pathname,
      title: registeredTitle,
    }
  }
  const currentPageTitle =
    registeredTitle ??
    (lastTitleRef.current?.pathname === location.pathname
      ? lastTitleRef.current.title
      : undefined)

  return (
    <>
      {/* header s */}
      <header className='cn-header-wrap fixed inset-x-0 z-20 mx-auto flex max-h-[100px] items-center justify-between border-b border-layout-brd bg-white'>
        {/*
          로고 블록과 페이지 제목을 한 그룹으로 묶는다.
          히스토리 탭이 하나도 없으면 가운데 블록(flex-1)이 렌더링되지 않는데,
          그때 제목이 그룹 밖에 있으면 justify-between 이 제목을 화면 가운데로
          보내버린다. 그룹 안에 있으면 탭 유무와 무관하게 항상 왼쪽에 붙는다.
        */}
        <div className='flex h-full min-w-0 items-center'>
        {/* headerLeft s */}
        {/*
          LNB 확장 상태에서는 이 블록의 폭을 LNB 폭(253px, _var.scss $lnb-width-extend)과
          똑같이 맞춘다. 그래야 다음 요소(페이지 제목)가 LNB 세로 구분선 오른쪽,
          본문이 시작하는 그리드 선에서 시작한다. 제목이 구분선을 걸치면 정렬이
          깨져 보인다. (기존 xl:ml-4 는 폭 계산에 끼지 않도록 xl:pl-4 로 바꿨다)
        */}
        <div
          className={`flex h-full items-center xl:pl-4 ${
            isLnbExtend ? 'xl:w-[253px] xl:shrink-0' : ''
          }`}
        >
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

        {/*
          현재 페이지 제목. 히스토리 탭에도 활성 탭으로 표시되지만, 탭이 많아지면
          활성 탭이 스크롤 밖으로 밀려 제목이 안 보일 수 있어 고정 위치에 둔다.

          ml-[26px] 는 본문 텍스트 시작선과의 정렬값이다.
          (LNB 253px 기준 + 본문 padding-left 10px + 기존 제목행 px-4 16px)
          20px 굵은 검정은 헤더의 다른 요소(14~15px)보다 튀어서 한 단계 낮췄다.
          긴 제목이 탭 영역을 침범하지 않도록 max-w + truncate 로 자른다.
        */}
        {currentPageTitle && (
          <h1
            className='ml-[26px] max-w-[240px] shrink-0 truncate text-[17px] font-semibold text-gray-800'
            title={currentPageTitle}
          >
            {currentPageTitle}
          </h1>
        )}
        </div>
        {/* 로고 + 제목 그룹 e */}

        {/* headerCenter s */}
        {pageHistory.length > 0 && (
          <div className='hidden min-w-0 flex-1 items-center justify-center px-2 2xl:flex'>
            <button
              className={`mr-1 flex h-[28px] w-[28px] flex-shrink-0 items-center justify-center rounded-full transition-colors ${canScrollLeft ? 'hover:bg-gray-100 text-gray-700' : 'text-gray-300 cursor-default'}`}
              onClick={() => canScrollLeft && tabScrollRef.current?.scrollBy({ left: -200, behavior: 'smooth' })}
            >
              <BsChevronLeft size={12} />
            </button>
            <div
              className='flex min-w-0 flex-1 gap-[10px] overflow-x-hidden'
              ref={tabScrollRef}
              onScroll={updateScrollState}
            >
              {pageHistory.map(v => (
                <div
                  className={`${location.pathname === v.pathname ? 'border-gray-550' : 'border-gray-250'} flex flex-shrink-0 items-center justify-between rounded-full border py-[4px] pl-[14px] pr-[8px] hover:bg-gray-100`}
                  key={v.pathname}
                >
                  <button
                    onClick={e => {
                      e.stopPropagation()
                      navigate(`${v.pathname}`, {
                        state: { navigationMode: 'history-tab' },
                      })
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
            <button
              className={`ml-1 flex h-[28px] w-[28px] flex-shrink-0 items-center justify-center rounded-full transition-colors ${canScrollRight ? 'hover:bg-gray-100 text-gray-700' : 'text-gray-300 cursor-default'}`}
              onClick={() => canScrollRight && tabScrollRef.current?.scrollBy({ left: 200, behavior: 'smooth' })}
            >
              <BsChevronRight size={12} />
            </button>
          </div>
        )}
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
                    <span className='font-bold'>{authEmployee?.adminName}</span>
                    님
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
