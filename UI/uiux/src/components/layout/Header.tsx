import imgLogo from '@/assets/images/logo.png'
// import imgLogoEN from '@/assets/images/logo_en.png'
import { useRef, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { classNames } from 'primereact/utils'
import { useOutsideClick } from '@/hook/useOutsideClick.tsx'
import { Button } from 'primereact/button'
import { LoginDlg } from '@/components'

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

// LNB 메뉴 리스트
const LNB_MENU: LnbMenu[] = [
  {
    label: '검사편람조회',
    // label: 'View Test Information',
    path: '/',
  },
  {
    label: '검사의뢰등록',
    // label: 'Test Registration',
    children: [
      {
        label: '의뢰등록',
        path: '/TestRequest',
        subPath: ['/TestRequestForm', '/TestRequestDetail'],
      },
      { label: '의뢰 엑셀 업로드', path: '/TestExcelUpload' },
    ],
  },
  {
    label: '결과조회',
    // label: 'View Genetic Test Results',
    path: '/TestResult',
  },
  {
    label: '결과등록',
    // label: 'Result Registration',
    path: 'https://www.naver.com',
    external: true,
  },
]

// LNB sub 메뉴 리스트
const LNB_SUB_MENU: LnbMenu[] = [
  {
    label: '사용자설정',
    path: '/Settings',
  },
  {
    label: '병원등록',
    path: '/Hospital',
  },
]

// 언어 리스트
const LANG_LIST = ['KOR', 'ENG']

export default function Header() {
  // LNB 2Depth 오픈
  const [openIndex, setOpenIndex] = useState<number | null>(null)
  // 언어 선택 메뉴 오픈
  const [isOpenLang, setIsOpenLang] = useState(false)
  // 사용자 메뉴 오픈
  const [isOpenUser, setIsOpenUser] = useState(false)
  // 로그인 유무
  const [isLogin, setIsLogin] = useState(false)
  // 선택된 언어
  const [lang, setLang] = useState<string>('KOR')
  // 로그인 모달 오픈
  const [visible, setVisible] = useState(false)

  const lnbRef = useRef<HTMLUListElement | null>(null)
  const langRef = useRef<HTMLUListElement | null>(null)
  const userRef = useRef<HTMLUListElement | null>(null)

  useOutsideClick(lnbRef, () => setOpenIndex(null))
  useOutsideClick(langRef, () => setIsOpenLang(false))
  useOutsideClick(userRef, () => setIsOpenUser(false))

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
          <h1 className='mr-[70px]'>
            <img alt='logo' className='h-auto max-w-full' src={imgLogo} />
            {/* 영문일때 로고 */}
            {/*<img alt='logo' className='h-auto max-w-full' src={imgLogoEN} />*/}
          </h1>
          {/* LNB 영역 */}
          <nav className='h-full'>
            <ul className='flex h-full items-center gap-x-[50px]'>
              {LNB_MENU.map((menu, index) => (
                <li key={menu.label} className='relative h-full'>
                  {menu.path ? (
                    <Link
                      className={classNames(
                        'flex h-full items-center px-[10px] hover:bg-blue-160 hover:text-blue-50',
                        // 영문일때만 class 추가
                        // 'desktop:w-auto w-min min-w-[120px]',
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
                        // 영문일때만 class 추가
                        // 'desktop:w-auto w-min min-w-[120px]',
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
          {/* 공지사항 영역 */}
          <li className='h-full'>
            <Link to='/Notice' className='flex h-full items-center text-[14px]'>
              공지사항
            </Link>
          </li>
          {/* 구분선 */}
          <li className='h-4 w-[1px] bg-gray-100' />
          {/* 언어선택 영역 */}
          <li className='relative h-full'>
            <button className='flex h-full items-center' onClick={() => setIsOpenLang(!isOpenLang)}>
              <i className='pi pi-globe mr-[7px] text-[18px]'></i>
              <span className='text-[14px]'>{lang}</span>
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
                        item === lang ? 'text-black' : 'text-gray-80',
                      )}
                      onClick={() => {
                        setLang(item)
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
                    'flex h-12 min-w-[280px] items-center justify-between gap-x-1 rounded-full border border-gray-100 pl-4 pr-6 text-[14px]',
                    // 영문일때만 class 추가
                    // 'min-w-auto desktop:min-w-[280px]'
                  )}
                  onClick={() => setIsOpenUser(!isOpenUser)}
                >
                  <div className='flex items-center gap-x-1'>
                    <span className='flex h-6 w-6 items-center justify-center rounded-full bg-green-160'>
                      <i className='pi pi-building text-green-40' />
                    </span>
                    <span
                      className={classNames(
                        'text-gray-50',
                        // 영문일때만 class 추가
                        // 'desktop:block hidden'
                      )}
                    >
                      강북삼성수원의원
                    </span>
                    <span className='text-black'>홍길동님</span>
                  </div>
                  <span className='flex h-6 w-6 items-center justify-center'>
                    <i className='pi pi-chevron-down'></i>
                  </span>
                </button>
                {isOpenUser && (
                  <ul
                    ref={userRef}
                    className='absolute right-0 top-full z-50 w-auto min-w-[200px] space-y-2.5 rounded border border-gray-110 bg-white px-5 py-2.5 shadow-[0_0_4px_rgba(0,0,0,0.15)]'
                  >
                    {LNB_SUB_MENU.map((menu) => (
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
                        onClick={() => {
                          setIsLogin(false)
                          setIsOpenUser(false)
                        }}
                      >
                        로그아웃
                      </Button>
                    </li>
                  </ul>
                )}
              </>
            ) : (
              <button
                className='h-12 rounded-full border border-gray-100 px-6 text-[14px]'
                onClick={() => setVisible(true)}
              >
                <span className='text-gray-50'>로그인</span>
              </button>
            )}
          </li>
        </ul>
      </div>

      {/* 로그인 모달 */}
      <LoginDlg visible={visible} setVisible={setVisible} setIsLogin={setIsLogin} />
    </header>
  )
}
