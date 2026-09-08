type MenuTreeNode = {
  menuId: string
  menuNm: string
  siteCd?: string
  upMenuId?: string
  menuDesc?: string
  depth: number
  sortOrder: number
  menuType: string
  menuIcon?: string
  resourceId?: string
  resourcePath?: string
  authCd?: string
  useYn: boolean
  children: MenuTreeNode[]
}

type MenuDetail = {
  menuId: string
  upMenuId?: string
  menuNm: string
  menuType: string
  menuIcon?: string
  resourceId?: number
  resourcePath?: string
  authCd?: string
  sortOrder: number
  menuDesc?: string
  useYn: boolean
  creator: string
  createDtime: string
  updater: string
  updateDtime: string
}

type MenuDetailResponse = MenuDetail

type MenuCreateCommand = Pick<
  MenuDetail,
  | 'upMenuId'
  | 'menuNm'
  | 'menuType'
  | 'menuIcon'
  | 'resourceId'
  | 'sortOrder'
  | 'menuDesc'
  | 'useYn'
>

type MenuUpdateCommand = Partial<MenuCreateCommand>

/**
 * LNB 메뉴 아이템 타입
 * API에서 가져온 MenuTreeNode를 프론트엔드에서 사용하기 위해 변환한 형태
 */
type MenuItemProps = {
  menuId?: number | string
  label: string
  path?: string
  subPath?: string[]
  isOpen?: boolean
  isSelected?: boolean
  iconTag?: any
  depth?: number
  subMenu?: MenuItemProps[]
}

export type {
  MenuTreeNode,
  MenuDetail,
  MenuDetailResponse,
  MenuCreateCommand,
  MenuUpdateCommand,
  MenuItemProps,
}
