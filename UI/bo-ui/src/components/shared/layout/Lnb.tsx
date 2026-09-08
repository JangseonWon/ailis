import { IconClose } from '@components/shared/icons'
import useDevice from '@hooks/shared/useDevice'
import useLnb from '@hooks/shared/useLnb'
import React from 'react'
import { BsChevronDown, BsChevronUp } from 'react-icons/bs'
import { Link } from 'react-router-dom'
import imgLogo from '@assets/images/common/logo_header.png'

function Lnb() {
  const { isMobile } = useDevice()
  const {
    isLnbExtend,
    navData,
    menuLoading,
    menuError,
    lnbRef,
    handleSubMenuToggle,
    renderChevronIcon,
    navigate, 
  } = useLnb()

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
          >
            <IconClose size={24} />
            <span className='sr-only'>Close menu</span>
          </button>
          {/* closeBtn e */}

          {/* logoBtn s */}
          <Link
            className='w-lnb flex h-[53px] items-center border-r border-layout-brd bg-white pl-6'
            to='/'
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
        {/* 로딩 중 */}
        {menuLoading && (
          <div className='flex h-full items-center justify-center'>
            <div className='text-gray-500'>메뉴를 불러오는 중...</div>
          </div>
        )}

        {/* 에러 발생 */}
        {menuError && !menuLoading && (
          <div className='flex h-full items-center justify-center'>
            <div className='text-red-500'>메뉴를 불러오는데 실패했습니다.</div>
          </div>
        )}

        {/* 메뉴 렌더링 */}
        {!menuLoading && !menuError && (
          <ul className='space-y-5 py-[10px]'>
            {navData.map((primaryItem, primaryIndex) => {
              const MenuIcon = primaryItem.iconTag
              return (
                <li className='relative min-h-[36px]' key={`1depth-${primaryItem.menuId}`}>
                  {primaryItem.path ? (
                    // 1 Depth : 하위메뉴 없는 경우 s
                    <button
                      className='w-full px-4 py-3 text-gray-900 hover:text-primary'
                      onClick={e => {
                        e.stopPropagation()
                        handleSubMenuToggle(primaryIndex, null, 1)
                        navigate(`${primaryItem.path}`, {
                          state: { navigationMode: 'menu' },
                        })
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
                        handleSubMenuToggle(primaryIndex, null, 1)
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
                          return (
                            <li
                              className='text-white'
                              key={`2depth-${secondaryItem.menuId ?? secondaryIndex}`}
                            >
                              {secondaryItem.path ? (
                                // 2 Depth : 하위메뉴 없는 경우 s
                                <button
                                  className={`${secondaryItem.isSelected && 'underline'} w-full py-[5px] text-start underline-offset-4 hover:underline`}
                                  onClick={e => {
                                    e.stopPropagation()
                                    handleSubMenuToggle(
                                      primaryIndex,
                                      secondaryIndex,
                                      2
                                    )
                                    navigate(`${secondaryItem.path}`, {
                                      state: { navigationMode: 'menu' },
                                    })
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
                                    handleSubMenuToggle(
                                      primaryIndex,
                                      secondaryIndex,
                                      2
                                    )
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
                                  {secondaryItem.subMenu.map(
                                    (tertiaryItem, tertiaryIndex) => {
                                      return (
                                        // 3 Depth s
                                        <li
                                          className='py-[5px]'
                                          key={`3depth-${tertiaryItem.menuId ?? tertiaryIndex}`}
                                        >
                                        {tertiaryItem.path && (
                                          <button
                                            className={`${tertiaryItem.isSelected && 'underline'} inline-block underline-offset-4 hover:underline`}
                                            onClick={e => {
                                              e.stopPropagation()
                                              navigate(tertiaryItem.path!, {
                                                state: {
                                                  navigationMode: 'menu',
                                                },
                                              })
                                            }}
                                          >
                                            - {tertiaryItem.label}
                                          </button>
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
        )}
      </div>
    </div>
  )
}

export default Lnb
