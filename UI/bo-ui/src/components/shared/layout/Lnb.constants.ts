import type { MenuItemProps } from '@/core/dto/system/menu.dto'
import {
  IconBuilding,
  IconFile,
  IconObjectColums,
  IconUsers,
} from '@components/shared/icons'

/**
 * 퍼블팀 협업용 Mock 메뉴 데이터
 * useMenuStore.ts의 USE_MOCK_DATA = true 설정 시 사용됨
 */
export const navigationData: MenuItemProps[] = [
  {
    menuId: 1,
    label: '대시보드',
    iconTag: IconObjectColums,
    isSelected: false,
    path: '/',
  },
  {
    menuId: 3,
    label: '회원관리',
    iconTag: IconUsers,
    isSelected: false,
    isOpen: false,
    subMenu: [
      {
        menuId: 31,
        label: '회원관리 1',
        isSelected: false,
        isOpen: false,
        subMenu: [
          {
            menuId: 311,
            label: '회원관리 1-1',
            path: '/member/1-1',
          },
          {
            menuId: 312,
            label: '회원관리 1-2',
            path: '/member/1-2',
          },
        ],
      },
      {
        menuId: 32,
        label: '회원관리 2',
        path: '/member/2',
      },
    ],
  },
  {
    menuId: 4,
    label: '시스템 관리',
    iconTag: IconBuilding,
    isSelected: false,
    isOpen: false,
    subMenu: [
      {
        menuId: 41,
        label: '부서관리',
        path: '/system/Department',
      },
      {
        menuId: 42,
        label: '사용자 관리',
        path: '/system/User',
        subPath: ['/system/UserDetail'],
      },
      {
        menuId: 43,
        label: '시스템 코드 관리',
        path: '/system/Code',
      },
      {
        menuId: 44,
        label: '메뉴관리',
        path: '/system/Menu',
      },
      {
        menuId: 45,
        label: '역할별 권한 설정',
        path: '/system/RoleAuth',
      },
      {
        menuId: 46,
        label: '기능별 권한 설정',
        path: '/system/FeatureAuth',
      },
      {
        menuId: 47,
        label: '사용자 메뉴 권한 조회',
        path: '/system/UserMenuAuth',
      },
      {
        menuId: 48,
        label: '접속로그',
        path: '/system/AccessLog',
      },
      {
        menuId: 49,
        label: '사용자 활동로그',
        path: '/system/UserActivityLog',
      },
      {
        menuId: 50,
        label: '배치작업관리',
        path: '/system/Batch',
      },
      {
        menuId: 51,
        label: '배치실행결과',
        path: '/system/BatchResult',
      },
      {
        menuId: 52,
        label: '메일/SMS 템플릿 관리',
        path: '/system/Template',
      },
      {
        menuId: 53,
        label: '공지사항관리',
        path: '/system/Notice',
        subPath: ['/system/NoticeDetail', '/system/NoticeView'],
      },
      {
        menuId: 54,
        label: '업무기준 코드관리',
        path: '/system/BusinessCode',
      },
    ],
  },
  {
    menuId: 5,
    label: '고객 관리',
    iconTag: IconFile,
    isSelected: false,
    isOpen: false,
    subMenu: [
      {
        menuId: 51,
        label: '고객관리',
        path: '/customer/Customer',
        subPath: ['/customer/CustomerDetail'],
      },
      {
        label: '고객수가관리',
        path: '/customer/Charge',
        subPath: ['/customer/Charge'],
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
  {
    label: '검사',
    iconTag: IconFile,
    isSelected: false,
    isOpen: false,
    subMenu: [
      {
        label: '검사코드 분류',
        path: '/Test/TestCode',
      },
      {
        label: '검사의뢰 서류',
        path: '/Test/TestDocument',
      },
      {
        label: '검체용기',
        path: '/Test/SpecimenContainer',
      },
      {
        label: '검체',
        path: '/Test/Specimen',
      },
      {
        label: '검사 참조항목',
        path: '/Test/TestReference',
      },
      {
        label: '검사 참조그룹',
        path: '/Test/TestReferenceGroup',
      },
      {
        label: '부서 검사종목',
        path: '/Test/DepartmentTest',
      },
      {
        label: '부서 검사종목 분류',
        path: '/Test/DepartmentTestClass',
      },
      {
        label: '검사종목',
        path: '/Test/TestItem',
      },
      {
        label: '검사의뢰등록',
        path: '/Test/TestRequest',
      },
      {
        label: '검사결과',
        path: '/Test/TestResult',
      },
      {
        label: '워크리스트',
        path: '/test/WorkList',
      },
      {
        label: '엑셀의뢰등록',
        path: '/test/ExcelRequest',
      },
      {
        label: '연동의뢰조회',
        path: '/test/LinkRequest',
      },
      {
        label: '검사의뢰조회',
        path: '/test/TestRequestSearch',
      },
      {
        label: '추가정보등록관리',
        path: '/test/CustomerAddManage',
      },
      {
        label: '시검/취소 신청 및 승인',
        path: '/test/TestManage',
      },
      {
        label: '검사항목 삭제리스트',
        path: '/test/TestDeleteList',
      },
      {
        label: '의뢰서 동의서 조회',
        path: '/test/ConsentSearch',
      },
    ],
  },
  {
    label: '통계',
    iconTag: IconFile,
    isSelected: false,
    isOpen: false,
    subMenu: [
      {
        label: '워크리스트 항목별 이전자료 검색',
        path: '/statistics/WorklistItemSearch',
      },
      {
        label: '임상검사코드 전체항목',
        path: '/statistics/ClinicalTestCode',
      },
      {
        label: '수가변경 승인처리',
        path: '/statistics/ChargeChangeApproval',
      },
      {
        label: '수진자별 TAT분석표',
        path: '/statistics/PatientTatAnalysis',
      },
    ],
  },
  {
    label: '청구수금',
    iconTag: IconFile,
    isSelected: false,
    isOpen: false,
    subMenu: [
      {
        label: '거래처 청구 관리',
        path: '/bill/CustomerBill',
      },
      {
        label: '해외거래처 청구 관리',
        path: '/bill/OverseasBill',
      },
      {
        label: '거래처 입출금 관리',
        path: '/bill/CustomerTransaction',
      },
      {
        label: '견적서 및 거래명세서',
        path: '/bill/Estimate',
      },
      {
        label: '의뢰내역서',
        path: '/bill/RequestDetails',
      },
      {
        label: '채권연령분석',
        path: '/bill/AgingAnalysis',
      },
      {
        label: '일별매출조회',
        path: '/bill/DailySales',
      },
      {
        label: '고객매출목표',
        path: '/api/SalesTarget',
      },
      {
        label: '마감정산비교[Labs]',
        path: '/bill/LabsClosingComparison',
      },
    ],
  },
]
