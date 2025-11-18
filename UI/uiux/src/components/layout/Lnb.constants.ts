import {
  IconBuilding,
  IconFile,
  IconObjectColums,
  IconUsers,
} from '@components/icons'

export interface MenuItemProps {
  label: string
  path?: string
  subPath?: string[]
  isOpen?: boolean
  isSelected?: boolean
  iconTag?: any
  depth?: number
  subMenu?: MenuItemProps[]
}

export const navigationData: MenuItemProps[] = [
  {
    label: '대시보드',
    iconTag: IconObjectColums,
    isSelected: false,
    path: '/',
  },
  {
    label: '공통관리',
    iconTag: IconFile,
    isSelected: false,
    isOpen: false,
    subMenu: [
      {
        label: '공통관리 1',
        isSelected: false,
        isOpen: false,
        subMenu: [
          {
            label: '공통관리 1-1',
            path: '/cmmn/1-1',
          },
          {
            label: '공통관리 1-2',
            path: '/cmmn/1-2',
          },
        ],
      },
      {
        label: '공통관리 2',
        isSelected: false,
        isOpen: false,
        subMenu: [
          {
            label: '공통관리 2-1',
            path: '/cmmn/2-1',
          },
          {
            label: '공통관리 2-2',
            path: '/cmmn/2-2',
          },
          {
            label: '공통관리 2-3',
            path: '/cmmn/2-3',
          },
        ],
      },
      {
        label: '공통관리 3',
        isSelected: false,
        isOpen: false,
        subMenu: [
          {
            label: '공통관리 3-1',
            path: '/cmmn/3-1',
          },
          {
            label: '공통관리 3-2',
            path: '/cmmn/3-2',
          },
        ],
      },
    ],
  },
  {
    label: '회원관리',
    iconTag: IconUsers,
    isSelected: false,
    isOpen: false,
    subMenu: [
      {
        label: '회원관리 1',
        isSelected: false,
        isOpen: false,
        subMenu: [
          {
            label: '회원관리 1-1',
            path: '/member/1-1',
          },
          {
            label: '회원관리 1-2',
            path: '/member/1-2',
          },
        ],
      },
      {
        label: '회원관리 2',
        path: '/member/2',
      },
    ],
  },
  {
    label: '시스템 관리',
    iconTag: IconBuilding,
    isSelected: false,
    isOpen: false,
    subMenu: [
      {
        label: '부서관리',
        path: '/system/Department',
      },
      {
        label: '사용자 관리',
        path: '/system/User',
        subPath: ['/system/UserDetail'],
      },
      {
        label: '시스템 코드 관리',
        path: '/system/Code',
      },
      {
        label: '메뉴관리',
        path: '/system/Menu',
      },
      {
        label: '역할별 권한 설정',
        path: '/system/RoleAuth',
      },
      {
        label: '기능별 권한 설정',
        path: '/system/FeatureAuth',
      },
      {
        label: '사용자 메뉴 권한 조회',
        path: '/system/UserMenuAuth',
      },
      {
        label: '접속로그',
        path: '/system/AccessLog',
      },
      {
        label: '사용자 활동로그',
        path: '/system/UserActivityLog',
      },
      {
        label: '배치작업관리',
        path: '/system/Batch',
      },
      {
        label: '배치실행결과',
        path: '/system/BatchResult',
      },
      {
        label: '메일/SMS 템플릿 관리',
        path: '/system/Template',
      },
      {
        label: '공지사항관리',
        path: '/system/Notice',
        subPath: ['/system/NoticeDetail', '/system/NoticeView'],
      },
      {
        label: '업무기준 코드관리',
        path: '/system/BusinessCode',
      },
    ],
  },
  {
    label: '고객 관리',
    iconTag: IconFile,
    isSelected: false,
    isOpen: false,
    subMenu: [
      {
        label: '고객관리',
        path: '/customer/Customer',
        subPath: ['/customer/CustomerDetail'],
      },
      {
        label: '고객수가관리',
        path: '/customer/Charge',
      },
      {
        label: '고객수가 승인처리',
        path: '/customer/ChargeApprove',
      },
      {
        label: '고객검사코드 맵핑',
        path: '/customer/TestCode',
      },
    ],
  },
]
