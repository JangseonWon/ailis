import { IconClose } from '@components/icons'
import { MenuItemProps, navigationData } from '@components/layout/Lnb.constants'
import useDevice from '@hooks/useDevice'
import useLnb from '@hooks/useLnb'
import { cloneDeep } from 'lodash'
import React, { startTransition, useEffect, useRef, useState } from 'react'
import { BsChevronDown, BsChevronUp } from 'react-icons/bs'
import { useSelector } from 'react-redux'
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom'
import imgLogo from '@assets/images/common/logo_header.png'

function Lnb() {
  const { isMobile } = useDevice()
  const { isLnbExtend } = useLnb()
  // const { hideDrawer } = useDrawer()
  const location = useLocation()

  const copiedNavigationData = cloneDeep(navigationData)
  const [navData, setNavData] = useState(navigationData)
  const navigate = useNavigate()

  // 현재 페이지 활성화
  const updateMenuState = (
    menu: MenuItemProps[],
    pathname: string
  ): MenuItemProps[] => {
    const newMenu: MenuItemProps[] = []
    menu.forEach(item => {
      const newItem = { ...item }
      if (
        newItem.path === pathname ||
        newItem.subPath?.some(subPathItem => subPathItem === pathname)
      ) {
        newItem.isOpen = true
        newItem.isSelected = true
      } else if (newItem.subMenu) {
        newItem.subMenu = updateMenuState(newItem.subMenu, pathname)
        newItem.isOpen = newItem.subMenu.some(subItem => subItem.isOpen)
        newItem.isSelected = newItem.subMenu.some(subItem => subItem.isSelected)
        newItem.subMenu.forEach(item2 => {
          item2.isOpen = true
        })
      }
      newMenu.push(newItem)
    })
    return newMenu
  }

  const updateMenuStateAllHide = (menu: MenuItemProps[]): MenuItemProps[] => {
    const newMenu: MenuItemProps[] = []
    menu.forEach(item => {
      const newItem = { ...item }
      newItem.isOpen = false
      newMenu.push(newItem)
    })
    return newMenu
  }

  useEffect(() => {
    setNavData(copiedNavigationData)
    startTransition(() => {
      setNavData((state: MenuItemProps[]) =>
        updateMenuState(state, location.pathname)
      )
    })
  }, [location.pathname])

  const lnbRef = useRef<HTMLDivElement | null>(null)

  useEffect(() => {
    const handleOutsideClose = (e: { target: any; currentTarget: any }) => {
      if (!isLnbExtend && !lnbRef.current?.contains(e.target)) {
        setNavData((state: MenuItemProps[]) => updateMenuStateAllHide(state))
      }
    }
    document.addEventListener('click', handleOutsideClose)

    return () => document.removeEventListener('click', handleOutsideClose)
  })

  const handleSubMenuToggle = (index: number, depth: number) => {
    setNavData((state: MenuItemProps[]) => {
      state.forEach((primaryItem, primaryIndex) => {
        if (depth === 1) {
          primaryItem.isOpen =
            primaryIndex === index ? !state[index].isOpen : false
          if (primaryItem.subMenu) {
            primaryItem.subMenu.forEach(secondaryItem => {
              // secondaryItem.isOpen = false
              secondaryItem.isOpen = true
            })
          }
        }
        if (depth === 2) {
          if (primaryItem.subMenu && primaryItem.isOpen) {
            primaryItem.subMenu.forEach((secondaryItem, secondaryIndex) => {
              // secondaryItem.isOpen = secondaryIndex === index ? !secondaryItem.isOpen : false
              secondaryItem.isOpen =
                secondaryIndex === index
                  ? !secondaryItem.isOpen
                  : secondaryItem.isOpen
            })
          }
        }
      })
      return [...state]
    })
  }

  const renderChevronIcon = (item: MenuItemProps) => {
    if (isLnbExtend) {
      return item.isOpen ? (
        <BsChevronUp size={12} />
      ) : (
        <BsChevronDown size={12} />
      )
    }
    return null
  }

  return (
    <div
      className={`cn-lnb-wrap fixed left-0 z-40 h-screen -translate-x-full font-bold transition-transform md:translate-x-0 ${
        isMobile ? '!top-0' : 'cn-top-header-h'
      }`}
      id='LnbBox'
    >
      {/* Mobile s */}
      {isMobile && (
        <>
          {/* closeBtn s */}
          <button
            className='absolute right-2.5 top-4 inline-flex items-center rounded-lg p-1.5 text-sm text-gray-400 hover:text-gray-900'
            type='button'
            // onClick={() => hideDrawer(DrawerType.LNB)}
          >
            <IconClose size={24} />
            <span className='sr-only'>Close menu</span>
          </button>
          {/* closeBtn e */}

          {/* logoBtn s */}
          <Link
            className='w-lnb flex h-[53px] items-center border-r border-layout-brd bg-white pl-6'
            to='/'
            // onClick={() => hideDrawer(DrawerType.LNB)}
          >
            <img alt='logoImg' className='h-[40%]' src={imgLogo} />
          </Link>
          {/* logoBtn e */}
        </>
      )}
      {/* Mobile e */}

      <div
        className={`cn-scrollbar-custom h-full overflow-y-auto border-r border-layout-brd bg-white ${isLnbExtend ? 'cn-lnb-w-extend' : 'cn-lnb-w-mini !overflow-visible'}`}
        ref={lnbRef}
      >
        <ul className='space-y-5 py-[10px]'>
          {navData.map((primaryItem, primaryIndex) => {
            const unique = `${Math.random()}`
            const MenuIcon = useSelector(() => primaryItem.iconTag)
            return (
              <li className='relative min-h-[36px]' key={`1depth-${unique}`}>
                {primaryItem.path ? (
                  // 1 Depth : 하위메뉴 없는 경우 s
                  <button
                    className='w-full px-4 py-3 text-gray-900 hover:text-primary'
                    onClick={e => {
                      e.stopPropagation()
                      handleSubMenuToggle(primaryIndex, 1)
                      navigate(`${primaryItem.path}`)
                    }}
                  >
                    <div
                      className={`flex items-center gap-x-[16px] ${(primaryItem.isOpen || primaryItem.isSelected) && 'font-black text-primary'}`}
                    >
                      <div className='flex items-center justify-center'>
                        {MenuIcon && <MenuIcon size={24} />}
                      </div>
                      {isLnbExtend && (
                        <span className='text-lg'>{primaryItem.label}</span>
                      )}
                    </div>
                  </button>
                ) : (
                  // 1 Depth : 하위메뉴 없는 경우 e
                  // 1 Depth : 하위메뉴 있는 경우 s
                  <button
                    className='w-full px-4 py-3'
                    onClick={e => {
                      e.stopPropagation()
                      handleSubMenuToggle(primaryIndex, 1)
                    }}
                  >
                    <div className='mr-[13px] flex items-center justify-between text-gray-900 hover:text-primary'>
                      <div
                        className={`flex items-center gap-x-[16px] ${(primaryItem.isOpen || primaryItem.isSelected) && 'font-black text-primary'}`}
                      >
                        <div className='flex items-center justify-center'>
                          {MenuIcon && <MenuIcon size={24} />}
                        </div>
                        {isLnbExtend && (
                          <span className='text-lg'>{primaryItem.label}</span>
                        )}
                      </div>
                      {renderChevronIcon(primaryItem)}
                    </div>
                  </button>
                  // 1 Depth : 하위메뉴 있는 경우 e
                )}
                {primaryItem.subMenu && primaryItem.isOpen && (
                  <ul
                    className={`mx-[10px] rounded-lg bg-primary py-[10px] text-base ${isLnbExtend ? 'pl-[40px] pr-[15px]' : 'absolute left-0 top-0 z-[100] !mt-[-10px] ml-[42px] w-[200px] border border-white px-6 py-4 shadow-md'}`}
                  >
                    {primaryItem.subMenu.map(
                      (secondaryItem, secondaryIndex) => {
                        const unique2 = `${Math.random()}`
                        return (
                          <li className='text-white' key={`2depth-${unique2}`}>
                            {secondaryItem.path ? (
                              // 2 Depth : 하위메뉴 없는 경우 s
                              <button
                                className={`${secondaryItem.isSelected && 'underline'} w-full py-[5px] text-start underline-offset-4 hover:underline`}
                                onClick={e => {
                                  e.stopPropagation()
                                  handleSubMenuToggle(secondaryIndex, 2)
                                  navigate(`${secondaryItem.path}`)
                                }}
                              >
                                <span>{secondaryItem.label}</span>
                              </button>
                            ) : (
                              // 2 Depth : 하위메뉴 없는 경우 e
                              // 2 Depth : 하위메뉴 있는 경우 s
                              <button
                                className='w-full py-[5px]'
                                onClick={e => {
                                  e.stopPropagation()
                                  handleSubMenuToggle(secondaryIndex, 2)
                                }}
                              >
                                <div
                                  className={`flex items-center justify-between underline-offset-4 hover:underline ${secondaryItem.isSelected && 'underline'}`}
                                >
                                  <span>{secondaryItem.label}</span>
                                  {secondaryItem.isOpen ? (
                                    <BsChevronUp size={12} />
                                  ) : (
                                    <BsChevronDown size={12} />
                                  )}
                                </div>
                              </button>
                              // 2 Depth : 하위메뉴 있는 경우 e
                            )}
                            {secondaryItem.subMenu && secondaryItem.isOpen && (
                              <ul className='pl-[10px]'>
                                {secondaryItem.subMenu.map(tertiaryItem => {
                                  const unique3 = `${Math.random()}`
                                  return (
                                    // 3 Depth s
                                    <li
                                      className='py-[5px]'
                                      key={`3depth-${unique3}`}
                                    >
                                      {tertiaryItem.path && (
                                        <NavLink
                                          className={`inline-block ${(location.pathname === tertiaryItem.path || tertiaryItem.subPath?.some(subPathItem => subPathItem === location.pathname)) && 'active'}`}
                                          to={tertiaryItem.path}
                                          onClick={e => {
                                            e.stopPropagation()
                                          }}
                                        >
                                          - {tertiaryItem.label}
                                        </NavLink>
                                      )}
                                    </li>
                                    // 3 Depth e
                                  )
                                })}
                              </ul>
                            )}
                          </li>
                        )
                      }
                    )}
                  </ul>
                )}
              </li>
            )
          })}
        </ul>
      </div>
    </div>
  )
}

export default Lnb
