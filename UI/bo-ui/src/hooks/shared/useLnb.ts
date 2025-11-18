import type { MenuItemProps } from '@/core/dto/system/menu.dto'
import { useGlobalStore } from '@store/useGlobalStore'
import { useMenuStore } from '@/store/useMenuStore'
import React, { startTransition, useEffect, useRef, useState } from 'react'
import { BsChevronDown, BsChevronUp } from 'react-icons/bs'
import { useLocation, useNavigate } from 'react-router-dom'

/**
 * LNB 메뉴 로직을 관리하는 커스텀 훅
 */
const useLnb = () => {
  const location = useLocation()
  const navigate = useNavigate()

  // 전역 상태
  const { isLnbExtend, toggleLnb } = useGlobalStore()
  const {
    menuItems,
    isLoading: menuLoading,
    error: menuError,
    loadMenu,
  } = useMenuStore()

  // 로컬 상태
  const [navData, setNavData] = useState<MenuItemProps[]>([])
  const lnbRef = useRef<HTMLDivElement | null>(null)

  // ========== 메뉴 상태 업데이트 함수들 ==========

  /**
   * 현재 경로에 따라 메뉴 활성화 상태 업데이트
   * 주의: 다른 메뉴의 isOpen 상태는 절대 변경하지 않음 (독립성 보장)
   */
  const updateMenuState = (menu: MenuItemProps[], pathname: string) => {
    // 모든 메뉴의 isSelected를 초기화
    const resetSelected = (items: MenuItemProps[]) => {
      items.forEach(item => {
        item.isSelected = false
        if (item.subMenu) {
          resetSelected(item.subMenu)
        }
      })
    }
    resetSelected(menu)

    // 현재 경로와 일치하는 메뉴 찾기 및 활성화
    const findAndActivateMenu = (items: MenuItemProps[], depth: number): boolean => {
      for (let i = 0; i < items.length; i++) {
        const item = items[i]

        // 정확한 경로 매칭
        if (
          item.path === pathname ||
          item.subPath?.some(subPath => subPath === pathname)
        ) {
          item.isSelected = true

          // 1depth인 경우 모든 하위 메뉴 펼치기
          if (depth === 1) {
            item.isOpen = true
            expandAllSubMenus(item)
          }

          return true
        }

        // 하위 메뉴에서 찾기
        if (item.subMenu) {
          const found = findAndActivateMenu(item.subMenu, depth + 1)
          if (found && depth === 1) {
            // 하위에서 찾았고 현재가 1depth면 펼치기
            item.isOpen = true
            expandAllSubMenus(item)
            return true
          } else if (found) {
            return true
          }
        }
      }
      return false
    }

    findAndActivateMenu(menu, 1)
  }

  /**
   * 모든 1depth 메뉴 닫기 (외부 클릭 시)
   */
  const updateMenuStateAllHide = (menu: MenuItemProps[]) => {
    menu.forEach(item => {
      item.isOpen = false
    })
  }

  /**
   * 재귀적으로 모든 하위 메뉴 펼치기
   */
  const expandAllSubMenus = (item: MenuItemProps) => {
    if (item.subMenu) {
      item.subMenu.forEach(subItem => {
        subItem.isOpen = true
        expandAllSubMenus(subItem)
      })
    }
  }

  /**
   * 재귀적으로 모든 하위 메뉴 닫기
   */
  const collapseAllSubMenus = (item: MenuItemProps) => {
    if (item.subMenu) {
      item.subMenu.forEach(subItem => {
        subItem.isOpen = false
        collapseAllSubMenus(subItem)
      })
    }
  }

  // ========== 이벤트 핸들러 ==========

  /**
   * 서브 메뉴 토글 핸들러
   * 주의: 클릭한 메뉴만 수정, 다른 메뉴는 절대 변경하지 않음
   */
  const handleSubMenuToggle = (
    primaryIndex: number,
    secondaryIndex: number | null,
    depth: number
  ) => {
    setNavData(state => {
      if (depth === 1) {
        // 1depth 메뉴 토글: primaryIndex로 정확한 메뉴 찾기
        const item = state[primaryIndex]
        item.isOpen = !item.isOpen

        if (item.isOpen) {
          // 펼칠 때: 모든 하위 메뉴 펼치기
          expandAllSubMenus(item)
        } else {
          // 닫을 때: 모든 하위 메뉴 닫기
          collapseAllSubMenus(item)
        }
      } else if (depth === 2 && secondaryIndex !== null) {
        // 2depth 메뉴 토글: primaryIndex와 secondaryIndex로 정확한 메뉴 찾기
        const primaryItem = state[primaryIndex]
        if (primaryItem.subMenu && primaryItem.subMenu[secondaryIndex]) {
          const secondaryItem = primaryItem.subMenu[secondaryIndex]
          secondaryItem.isOpen = !secondaryItem.isOpen

          if (secondaryItem.isOpen) {
            // 펼칠 때: 모든 하위 메뉴 펼치기
            expandAllSubMenus(secondaryItem)
          } else {
            // 닫을 때: 모든 하위 메뉴 닫기
            collapseAllSubMenus(secondaryItem)
          }
        }
      }

      return [...state]
    })
  }

  /**
   * 펼침 아이콘 렌더링
   */
  const renderChevronIcon = (item: MenuItemProps): React.ReactElement | null => {
    if (!item.subMenu || item.subMenu.length === 0) {
      return null
    }

    if (isLnbExtend) {
      return item.isOpen
        ? React.createElement(BsChevronUp, { size: 12 })
        : React.createElement(BsChevronDown, { size: 12 })
    }
    return null
  }

  // ========== Effects ==========

  // 컴포넌트 마운트 시 메뉴 로드
  useEffect(() => {
    loadMenu()
  }, [loadMenu])

  // store의 메뉴 데이터를 navData에 설정
  useEffect(() => {
    if (menuItems && menuItems.length > 0) {
      setNavData(menuItems)
    }
  }, [menuItems])

  // 현재 경로에 따라 메뉴 활성화
  useEffect(() => {
    if (navData.length > 0) {
      startTransition(() => {
        setNavData(state => {
          updateMenuState(state, location.pathname)
          return [...state]
        })
      })
    }
  }, [location.pathname, navData.length])

  // 외부 클릭 시 메뉴 닫기 (미니 모드일 때)
  useEffect(() => {
    const handleOutsideClose = (e: { target: any }) => {
      if (!isLnbExtend && !lnbRef.current?.contains(e.target)) {
        setNavData(state => {
          updateMenuStateAllHide(state)
          return [...state]
        })
      }
    }
    document.addEventListener('click', handleOutsideClose)

    return () => document.removeEventListener('click', handleOutsideClose)
  })

  // ========== Return ==========

  return {
    // 전역 상태
    isLnbExtend,
    toggleLnb,

    // 메뉴 데이터
    navData,
    menuLoading,
    menuError,

    // Refs
    lnbRef,

    // 핸들러
    handleSubMenuToggle,
    renderChevronIcon,

    // 유틸
    navigate,
  }
}

export default useLnb
