import imgLogo from '@/assets/images/logo.png'
import imgLogoEN from '@/assets/images/logo_en.png'
import { useRef, useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { classNames } from 'primereact/utils'
import { useOutsideClick } from '@/hooks/useOutsideClick.tsx'
import { Button } from 'primereact/button'
import { useAuthStore } from '@/store/useAuthStore'
import authService from '@/core/services/auth.service'
import LoginExtension from '@/components/layout/LoginExtension'
import { useTranslation } from 'react-i18next'

interface LnbMenu {
  label: string
  path?: string
  external?: boolean
  subPath?: string[]
  children?: {
    label: string
    path: string
    subPath?: string[]
  }[]
}

// 언어 리스트
const LANG_LIST = ['KOR', 'ENG']

export default function Header() {
  const { t, i18n } = useTranslation('component/Header')
  const { isLogin, user, clearUser } = useAuthStore()

  // LNB 메뉴 리스트 (언어 변경 시 재렌더링을 위해 컴포넌트 내부에 정의)
  const LNB_MENU: LnbMenu[] = [
    // 검사편람조회: 임시 비노출 처리
    // {
    //   label: t('menu.testManual'),
    //   path: '/',
    // },
    {
      label: t('menu.testRequest'),
      children: [
        {
          label: t('menu.testRequestSub'),
          path: '/TestRequest',
          subPath: ['/', '/TestRequestForm', '/TestRequestDetail'],
        },
        { label: t('menu.testExcelUpload'), path: '/TestExcelUpload' },
      ],
    },
    {
      label: t('menu.testResult'),
      path: '/TestResult',
    },
  ]

  // LNB sub 메뉴 리스트
  const LNB_SUB_MENU: (LnbMenu & { visible?: boolean })[] = [
    {
      label: t('menu.settings'),
      path: '/Settings',
      visible: false,
    },
    ...(user?.frgnAcctYn ? [{ label: t('menu.hospital'), path: '/Hospital', visible: false }] : []),
  ]

  // LNB 2Depth 오픈
  const [openIndex, setOpenIndex] = useState<number | null>(null)
  // 언어 선택 메뉴 오픈
  const [isOpenLang, setIsOpenLang] = useState(false)
  // 사용자 메뉴 오픈
  const [isOpenUser, setIsOpenUser] = useState(false)

  // 현재 언어 표시값
  const displayLang = i18n.language === 'en' ? 'ENG' : 'KOR'

  // 사용자 매뉴얼 경로 (로그인: 해외 계정 여부 기준, 비로그인: 현재 언어 기준)
  const manualPath = (user ? user.frgnAcctYn : i18n.language === 'en')
    ? '/manual/fo-en/index.html'
    : '/manual/fo/index.html'

  const handleLogout = async () => {
    try {
      await authService.logout()
    } finally {
      sessionStorage.removeItem('timeLeftToken')
      clearUser()
      setIsOpenUser(false)
      navigate('/')
    }
  }

  const lnbRef = useRef<HTMLUListElement | null>(null)
  const langRef = useRef<HTMLUListElement | null>(null)
  const userRef = useRef<HTMLUListElement | null>(null)

  useOutsideClick(lnbRef, () => setOpenIndex(null))
  useOutsideClick(langRef, () => setIsOpenLang(false))
  useOutsideClick(userRef, () => setIsOpenUser(false))

  const navigate = useNavigate()
  const { pathname } = useLocation()

  // LNB 메뉴 클릭 이벤트
  const handleClick = (menu: any, index: number) => {
    if (menu.children) {
      setOpenIndex(openIndex === index ? null : index)
    }
  }

  // 현재 선택된 메뉴 스타일 활성화
  const isActive = (menu: any) => {
    if (menu.path && (pathname === menu.path || menu.subPath?.includes(pathname))) {
      return true
    }
    if (menu.children) {
      return menu.children.some(
        (child: { label: string; path: string; subPath?: string[] }) =>
          pathname === child.path || child.subPath?.includes(pathname),
      )
    }
    return false
  }

  return (
    <header className='sticky top-0 z-40 bg-white after:absolute after:bottom-0 after:left-0 after:h-[1px] after:w-full after:bg-gradient-to-r after:from-[#248437] after:to-[#00609F]'>
      <div className='mx-auto flex h-[70px] max-w-[1920px] items-center justify-between px-[20px]'>
        {/* 좌측 영역 */}
        <div className='flex h-full items-center'>
          {/* 로고 영역 */}
          <h1 className='mr-[20px] lg:mr-[70px]'>
            {i18n.language === 'en' ? (
              <img alt='logo' className='h-auto max-w-full' src={imgLogoEN} />
            ) : (
              <img alt='logo' className='h-auto max-w-full' src={imgLogo} />
            )}
          </h1>
          {/* LNB 영역 */}
          <nav className='h-full'>
            <ul className='flex h-full items-center gap-x-[16px] lg:gap-x-[50px]'>
              {LNB_MENU.map((menu, index) => (
                <li key={menu.label} className='relative h-full'>
                  {menu.path ? (
                    <Link
                      className={classNames(
                        'flex h-full items-center px-[10px] hover:bg-blue-160 hover:text-blue-50',
                        i18n.language === 'en' && 'w-min min-w-[120px] desktop:w-auto',
                        isActive(menu) && 'text-blue-50',
                      )}
                      target={menu.external ? '_blank' : undefined}
                      to={menu.path}
                    >
                      {menu.label}
                    </Link>
                  ) : (
                    <button
                      className={classNames(
                        'flex h-full items-center px-[10px] text-left hover:bg-blue-160 hover:text-blue-50',
                        i18n.language === 'en' && 'w-min min-w-[120px] desktop:w-auto',
                        isActive(menu) && 'text-blue-50',
                      )}
                      type='button'
                      onClick={(e) => {
                        e.stopPropagation()
                        handleClick(menu, index)
                      }}
                    >
                      {menu.label}
                    </button>
                  )}

                  {menu.children && openIndex === index && (
                    <ul
                      ref={lnbRef}
                      className='absolute left-1/2 top-full z-50 -mt-[10px] w-[200px] -translate-x-1/2 space-y-2.5 rounded border border-gray-110 bg-white px-5 py-2.5 shadow-[0_0_4px_rgba(0,0,0,0.15)]'
                    >
                      {menu.children.map((child) => (
                        <li key={child.label}>
                          <Link
                            to={child.path}
                            className={classNames(
                              'block rounded p-2.5 hover:bg-gray-140',
                              pathname === child.path || child.subPath?.includes(pathname)
                                ? 'text-black'
                                : 'text-gray-80',
                            )}
                            onClick={() => setOpenIndex(null)}
                          >
                            {child.label}
                          </Link>
                        </li>
                      ))}
                    </ul>
                  )}
                </li>
              ))}
            </ul>
          </nav>
        </div>
        {/* 우측 영역 */}
        <ul className='flex h-full items-center gap-[16px]'>
          {/* 사용자 매뉴얼 영역 */}
          <li className='h-full'>
            <a
              href={manualPath}
              target='_blank'
              rel='noopener noreferrer'
              className='flex h-full items-center text-[14px]'
            >
              {t('userManual')}
            </a>
          </li>
          {/* 구분선 */}
          <li className='h-4 w-[1px] bg-gray-100' />
          {/* 공지사항 영역 */}
          <li className='h-full'>
            <Link to='/Notice' className='flex h-full items-center text-[14px]'>
              {t('notice')}
            </Link>
          </li>
          {/* 구분선 */}
          <li className='h-4 w-[1px] bg-gray-100' />
          {/* 언어선택 영역 */}
          <li className='relative h-full'>
            <button className='flex h-full items-center' onClick={() => setIsOpenLang(!isOpenLang)}>
              <i className='pi pi-globe mr-[7px] text-[18px]'></i>
              <span className='text-[14px]'>{displayLang}</span>
              <i className='pi pi-chevron-down ml-[20px]'></i>
            </button>
            {isOpenLang && (
              <ul
                ref={langRef}
                className='absolute left-1/2 top-full z-50 -mt-[10px] w-auto min-w-[100px] -translate-x-1/2 space-y-2.5 rounded border border-gray-110 bg-white px-5 py-2.5 shadow-[0_0_4px_rgba(0,0,0,0.15)]'
              >
                {LANG_LIST.map((item) => (
                  <li key={item}>
                    <button
                      className={classNames(
                        'rounded p-2.5 hover:bg-gray-140',
                        item === displayLang ? 'text-black' : 'text-gray-80',
                      )}
                      onClick={() => {
                        i18n.changeLanguage(item === 'ENG' ? 'en' : 'ko')
                        setIsOpenLang(false)
                      }}
                    >
                      {item}
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </li>
          {/* 로그인 영역 */}
          <li className='relative'>
            {isLogin ? (
              <>
                <button
                  className={classNames(
                    'flex h-12 items-center justify-between gap-x-1 rounded-full border border-gray-100 pl-4 pr-6 text-[14px]',
                    i18n.language === 'en'
                      ? 'min-w-auto desktop:min-w-[280px]'
                      : 'lg:min-w-[280px]',
                  )}
                  onClick={() => setIsOpenUser(!isOpenUser)}
                >
                  <div className='flex items-center gap-x-1'>
                    <span className='flex h-6 w-6 items-center justify-center rounded-full bg-green-160'>
                      <i className='pi pi-building text-green-40' />
                    </span>
                    <span
                      className={
                        i18n.language === 'en'
                          ? 'hidden text-gray-50 desktop:block'
                          : 'hidden text-gray-50 lg:block'
                      }
                    >
                      {user?.custNm}
                    </span>
                    <span className='text-black'>
                      {user?.loginNm}
                      {t('userSuffix')}
                    </span>
                  </div>
                  <span className='flex h-6 w-6 items-center justify-center'>
                    <i className='pi pi-chevron-down'></i>
                  </span>
                </button>
                <ul
                  ref={userRef}
                  className={classNames(
                    'absolute right-0 top-full z-50 w-auto min-w-[200px] space-y-2.5 rounded border border-gray-110 bg-white px-5 py-2.5 shadow-[0_0_4px_rgba(0,0,0,0.15)]',
                    !isOpenUser && 'hidden',
                  )}
                >
                  <li>
                    <LoginExtension />
                  </li>
                  {LNB_SUB_MENU.filter((menu) => menu.visible !== false).map((menu) => (
                    <li key={menu.label}>
                      <Link
                        to={menu.path!}
                        className={classNames(
                          'block rounded p-2.5 hover:bg-gray-140',
                          pathname === menu.path || menu.subPath?.includes(pathname)
                            ? 'text-black'
                            : 'text-gray-80',
                        )}
                        onClick={() => setIsOpenUser(false)}
                      >
                        {menu.label}
                      </Link>
                    </li>
                  ))}
                  <li>
                    <Button
                      severity='danger'
                      className='w-full'
                      type='button'
                      onClick={handleLogout}
                    >
                      {t('logout')}
                    </Button>
                  </li>
                </ul>
              </>
            ) : (
              <button
                className='h-12 rounded-full border border-gray-100 px-6 text-[14px]'
                onClick={() => navigate('/login')}
              >
                <span className='text-gray-50'>{t('login')}</span>
              </button>
            )}
          </li>
        </ul>
      </div>
    </header>
  )
}
