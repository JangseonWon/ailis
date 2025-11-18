import NoticePage from '@pages/common/Notice'
import ChargePage from '@pages/customer/Charge'
import ChargeApprovePage from '@pages/customer/ChargeApprove'
import CustomerPage from '@pages/customer/Customer'
import CustomerDetailPage from '@pages/customer/CustomerDetail'
import CustomerTestCodePage from '@pages/customer/TestCode'
import DashboardPage from '@pages/dashboard/Dashboard'
import AccessLogPage from '@pages/system/AccessLog'
import BatchPage from '@pages/system/Batch'
import BatchResultPage from '@pages/system/BatchResult'
import BusinessCodePage from '@pages/system/BusinessCode'
import BusinessCodeDetailPage from '@pages/system/BusinessCodeDetail'
import CodePage from '@pages/system/Code'
import DepartmentPage from '@pages/system/Department'
import FeatureAuthPage from '@pages/system/FeatureAuth'
import ResourceDetailPage from '@pages/system/FeatureAuthDetail'
import MenuPage from '@pages/system/Menu'
import SystemNoticePage from '@pages/system/Notice'
import NoticeDetailPage from '@pages/system/NoticeDetail'
import NoticeViewPage from '@pages/system/NoticeView'
import RoleAuthPage from '@pages/system/RoleAuth'
import TemplatePage from '@pages/system/Template'
import UserPage from '@pages/system/User'
import UserActivityLogPage from '@pages/system/UserActivityLog'
import UserDetailPage from '@pages/system/UserDetail'
import UserMenuAuthPage from '@pages/system/UserMenuAuth'
import DepartmentTestPage from '@pages/test/DepartmentTest'
import DepartmentTestClassPage from '@pages/test/DepartmentTestClass'
import SpecimenPage from '@pages/test/Specimen'
import SpecimenContainerPage from '@pages/test/SpecimenContainer'
import TestCodePage from '@pages/test/TestCode'
import TestDocumentPage from '@pages/test/TestDocument'
import TestItemPage from '@pages/test/TestItem'
import TestReferencePage from '@pages/test/TestReference'

const routerPage = [
  {
    path: '/',
    element: <DashboardPage />,
    exact: true,
  },
  {
    path: '/dashboard',
    element: <DashboardPage />,
    exact: true,
  },
  {
    path: '/common/Notice',
    element: <NoticePage />,
    exact: true,
  },
  {
    path: '/system/Department',
    element: <DepartmentPage />,
    exact: true,
  },
  {
    path: '/system/User',
    element: <UserPage />,
    exact: true,
  },
  {
    path: '/system/UserDetail',
    element: <UserDetailPage />,
    exact: true,
  },
  {
    path: '/system/UserDetail/:userId',
    element: <UserDetailPage />,
    exact: true,
  },
  {
    path: '/system/Code',
    element: <CodePage />,
    exact: true,
  },
  {
    path: '/system/Menu',
    element: <MenuPage />,
    exact: true,
  },
  {
    path: '/system/RoleAuth',
    element: <RoleAuthPage />,
    exact: true,
  },
  {
    path: '/system/FeatureAuth',
    element: <FeatureAuthPage />,
    exact: true,
  },
  {
    path: '/system/ResourceDetail',
    element: <ResourceDetailPage />,
    exact: true,
  },
  {
    path: '/system/ResourceDetail/:resourceId',
    element: <ResourceDetailPage />,
    exact: true,
  },
  {
    path: '/system/UserMenuAuth',
    element: <UserMenuAuthPage />,
    exact: true,
  },
  {
    path: '/system/AccessLog',
    element: <AccessLogPage />,
    exact: true,
  },
  {
    path: '/system/UserActivityLog',
    element: <UserActivityLogPage />,
    exact: true,
  },
  {
    path: '/system/Batch',
    element: <BatchPage />,
    exact: true,
  },
  {
    path: '/system/BatchResult',
    element: <BatchResultPage />,
    exact: true,
  },
  {
    path: '/system/Template',
    element: <TemplatePage />,
    exact: true,
  },
  {
    path: '/system/Notice',
    element: <SystemNoticePage />,
    exact: true,
  },
  {
    path: '/system/NoticeDetail',
    element: <NoticeDetailPage />,
    exact: true,
  },
  {
    path: '/system/NoticeDetail/:notiId',
    element: <NoticeDetailPage />,
    exact: true,
  },
  {
    path: '/system/NoticeView/:notiId',
    element: <NoticeViewPage />,
    exact: true,
  },
  {
    path: '/system/BusinessCode',
    element: <BusinessCodePage />,
    exact: true,
  },
  {
    path: '/system/BusinessCodeDetail',
    element: <BusinessCodeDetailPage />,
    exact: true,
  },
  // 고객 관리
  {
    path: '/customer/Customer',
    element: <CustomerPage />,
    exact: true,
  },
  {
    path: '/customer/CustomerDetail',
    element: <CustomerDetailPage />,
    exact: true,
  },
  {
    path: '/customer/CustomerDetail/:custMstId',
    element: <CustomerDetailPage />,
    exact: true,
  },
  {
    path: '/customer/Charge',
    element: <ChargePage />,
    exact: true,
  },
  {
    path: '/customer/ChargeApprove',
    element: <ChargeApprovePage />,
    exact: true,
  },
  {
    path: '/customer/TestCode',
    element: <CustomerTestCodePage />,
    exact: true,
  },
  // 검사
  {
    path: '/test/TestCode',
    element: <TestCodePage />,
    exact: true,
  },
  {
    path: '/test/TestDocument',
    element: <TestDocumentPage />,
    exact: true,
  },
  {
    path: '/test/SpecimenContainer',
    element: <SpecimenContainerPage />,
    exact: true,
  },
  {
    path: '/test/Specimen',
    element: <SpecimenPage />,
    exact: true,
  },
  {
    path: '/test/TestReference',
    element: <TestReferencePage />,
    exact: true,
  },
  {
    path: '/Test/DepartmentTest',
    element: <DepartmentTestPage />,
    exact: true,
  },
  {
    path: '/Test/DepartmentTestClass',
    element: <DepartmentTestClassPage />,
    exact: true,
  },
  {
    path: '/Test/TestItem',
    element: <TestItemPage />,
    exact: true,
  },
]

export default routerPage
