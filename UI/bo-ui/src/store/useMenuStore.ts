import type { MenuItemProps, MenuTreeNode } from '@/core/dto/system/menu.dto'
import menuService from '@/core/services/system/menu.service'
import {
  CashRegister,
  ClipboardCheck,
  Cog,
  Document,
  ECommerce,
  Health,
  IconBuilding,
  IconFile,
  IconObjectColums,
  IconUsers,
} from '@components/shared/icons'
import { create } from 'zustand'
import { navigationData } from '@/components/shared/layout/Lnb.constants'

/**
 * Mock 데이터 사용 여부 플래그
 *
 * - true: Lnb.constants.ts의 navigationData 사용 (퍼블팀 협업 시)
 * - false: API에서 메뉴 데이터 가져오기 (개발/운영 환경)
 */
const USE_MOCK_DATA = false

// 아이콘 문자열을 컴포넌트로 매핑
const iconMap: Record<string, any> = {
  IconObjectColums,
  IconBuilding,
  IconUsers,
  IconFile,
  CashRegister,
  ClipboardCheck,
  Cog,
  Document,
  ECommerce,
  Health,
}

const getIconComponent = (iconName?: string): any => {
  if (!iconName) return IconFile
  return iconMap[iconName] || IconFile
}

const convertNodeToMenuItem = (node: MenuTreeNode): MenuItemProps => {
  const menuItem: MenuItemProps = {
    menuId: node.menuId,
    label: node.menuNm,
    path: node.resourcePath || undefined,
    iconTag: getIconComponent(node.menuIcon),
    depth: node.depth,
    isOpen: false,
    isSelected: false,
  }

  if (node.children && node.children.length > 0) {
    menuItem.subMenu = node.children.map(child => convertNodeToMenuItem(child))
  }

  return menuItem
}

const convertMenuTreeToMenuItems = (
  menuTree: MenuTreeNode[]
): MenuItemProps[] => {
  return menuTree.map(node => convertNodeToMenuItem(node))
}

const findActiveMenu = (items: MenuItemProps[]): MenuItemProps | undefined => {
  for (const item of items) {
    if (item.isSelected) return item
    if (item.subMenu) {
      const found = findActiveMenu(item.subMenu)
      if (found) return found
    }
  }
  return undefined
}

export interface MenuStore {
  // 메뉴 데이터 (변환된 형태로 저장)
  menuItems: MenuItemProps[]

  // 원본 메뉴 트리 데이터 (필요시 사용)
  menuTreeData: MenuTreeNode[] | null

  // 로딩 상태
  isLoading: boolean

  // 에러 상태
  error: string | null

  // 메뉴 데이터가 로드되었는지 여부
  isInitialized: boolean

  // 액션: 메뉴 데이터 로드
  loadMenu: () => Promise<void>

  // 액션: 메뉴 데이터 초기화 (로그아웃 시 등)
  resetMenu: () => void

  // 액션: 메뉴 데이터 직접 설정 (캐시된 데이터 사용 시)
  setMenuData: (menuTree: MenuTreeNode[]) => void

  // 액션: 현재 셀렉트된 메뉴 정보
  findSelectedItem: (items: MenuItemProps[]) => MenuItemProps | undefined
}

export const useMenuStore = create<MenuStore>((set, get) => ({
  menuItems: [],
  menuTreeData: null,
  isLoading: false,
  error: null,
  isInitialized: false,

  loadMenu: async () => {
    // 이미 로딩 중이면 중복 호출 방지
    if (get().isLoading) {
      return
    }

    // 이미 초기화되었으면 다시 로드하지 않음
    if (get().isInitialized && get().menuItems.length > 0) {
      return
    }

    set({ isLoading: true, error: null })

    try {
      let menuTreeData: MenuTreeNode[]
      let menuItems: MenuItemProps[]

      if (USE_MOCK_DATA) {
        // Mock 데이터 사용 (퍼블팀 협업 시)

        // navigationData는 이미 MenuItemProps[] 형태이므로 직접 사용
        menuItems = navigationData

        // menuTreeData는 null로 설정 (Mock 모드에서는 원본 트리 불필요)
        menuTreeData = [] as MenuTreeNode[]
      } else {
        // API 호출 (개발/운영 환경)
        const response = await menuService.getMyMenuTree()
        menuTreeData = response.data

        // 메뉴 트리를 MenuItemProps로 변환
        menuItems = convertMenuTreeToMenuItems(menuTreeData)
      }

      set({
        menuTreeData: USE_MOCK_DATA ? null : menuTreeData,
        menuItems,
        isLoading: false,
        error: null,
        isInitialized: true,
      })
    } catch (error) {
      set({
        isLoading: false,
        error: '메뉴를 불러오는데 실패했습니다.',
        isInitialized: false,
      })
      console.error('Failed to load menu:', error)
    }
  },

  resetMenu: () => {
    set({
      menuItems: [],
      menuTreeData: null,
      isLoading: false,
      error: null,
      isInitialized: false,
    })
  },

  setMenuData: menuTree => {
    const menuItems = convertMenuTreeToMenuItems(menuTree)
    set({
      menuTreeData: menuTree,
      menuItems,
      isInitialized: true,
    })
  },

  findSelectedItem: items => {
    return findActiveMenu(items)
  },
}))
