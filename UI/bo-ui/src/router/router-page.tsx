import SalesTargetPage from '@pages/api/SalesTarget'
import AgingAnalysisPage from '@pages/bill/AgingAnalysis'
import CustomerBillPage from '@pages/bill/CustomerBill'
import CustomerTransactionPage from '@pages/bill/CustomerTransaction'
import DailySalesPage from '@pages/bill/DailySales'
import EstimatePage from '@pages/bill/Estimate'
import LabsClosingComparisonPage from '@pages/bill/LabsClosingComparison'
import OverseasBillPage from '@pages/bill/OverseasBill'
import RequestDetailsPage from '@pages/bill/RequestDetails'
import NoticePage from '@pages/common/Notice'
import ChargePage from '@pages/customer/Charge'
import ChargeApprovePage from '@pages/customer/ChargeApprove'
import CustomerPage from '@pages/customer/Customer'
import CustomerDetailPage from '@pages/customer/CustomerDetail'
import ExrtManagementPage from '@pages/customer/ExrtManagement'
import CustomerTestCodePage from '@pages/customer/TestCode'
import DashboardPage from '@pages/dashboard/Dashboard'
import StatisticsDetail from '@pages/statistics/StatisticsDetail'
import WorklistItemSearchPage from '@pages/statistics/WorklistItemSearch'
import ClinicalTestCodePage from '@pages/statistics/ClinicalTestCode'
import ChargeChangeApprovalPage from '@pages/statistics/ChargeChangeApproval'
import PatientTatAnalysisPage from '@pages/statistics/PatientTatAnalysis'
import AccessLogPage from '@pages/system/AccessLog'
import BatchPage from '@pages/system/Batch'
import BatchResultPage from '@pages/system/BatchResult'
import BusinessCodePage from '@pages/system/BusinessCode'
import BusinessCodeDataPage from '@pages/system/BusinessCodeData'
import BusinessCodeDetailPage from '@pages/system/BusinessCodeDetail'
import CodePage from '@pages/system/Code'
import DepartmentPage from '@pages/system/Department'
import HolyYearPage from '@pages/system/HolyYear'
import FeatureAuthPage from '@pages/system/FeatureAuth'
import ResourceDetailPage from '@pages/system/FeatureAuthDetail'
import MenuPage from '@pages/system/Menu'
import SystemNoticePage from '@pages/system/Notice'
import NoticeDetailPage from '@pages/system/NoticeDetail'
import NoticeViewPage from '@pages/system/NoticeView'
import RoleAuthPage from '@pages/system/RoleAuth'
import SmsLogPage from '@pages/system/SmsLog'
import TemplatePage from '@pages/system/Template'
import UserPage from '@pages/system/User'
import UserActivityLogPage from '@pages/system/UserActivityLog'
import UserDetailPage from '@pages/system/UserDetail'
import UserMenuAuthPage from '@pages/system/UserMenuAuth'
import ConsentSearchPage from '@pages/tst/ConsentSearch'
import CustItemSalesPage from '@pages/tst/CustItemSales'
import DepartmentTestPage from '@pages/tst/DepartmentTest'
import DepartmentTestClassPage from '@pages/tst/DepartmentTestClass'
import ExcelRequestPage from '@pages/tst/ExcelRequest'
import LimsSendFailListPage from '@pages/tst/LimsSendFailList'
import LinkRequestPage from '@pages/tst/LinkRequest'
import PatientDeleteListPage from '@pages/tst/PatientDeleteList'
import SpecimenPage from '@pages/tst/Specimen'
import SpecimenContainerPage from '@pages/tst/SpecimenContainer'
import TestCodePage from '@pages/tst/TestCode'
import TestDocumentPage from '@pages/tst/TestDocument'
import TestItemPage from '@pages/tst/TestItem'
import TestManagePage from '@pages/tst/TestManage'
import TestReferencePage from '@pages/tst/TestReference'
import TestReferenceGroupPage from '@pages/tst/TestReferenceGroup'
import TestRequestPage from '@pages/tst/TestRequest'
import TestRequestSearchPage from '@pages/tst/TestRequestSearch'
import TestResultPage from '@pages/tst/TestResult'
import TstAmendPage from '@pages/tst/TstAmend'
import WorkListPage from '@pages/tst/WorkList'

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
    path: '/system/HolyYear',
    element: <HolyYearPage />,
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
    path: '/system/SmsLog',
    element: <SmsLogPage />,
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
    path: '/system/BusinessCodeData',
    element: <BusinessCodeDataPage />,
    exact: true,
  },
  // {
  //   path: '/system/BusinessCodeDetail',
  //   element: <BusinessCodeDetailPage />,
  //   exact: true,
  // },
  {
    path: '/system/BusinessCodeDetail/:businessCd',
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
  {
    path: '/customer/Exrt',
    element: <ExrtManagementPage />,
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
    path: '/test/TestReferenceGroup',
    element: <TestReferenceGroupPage />,
    exact: true,
  },
  {
    path: '/test/DepartmentTest',
    element: <DepartmentTestPage />,
    exact: true,
  },
  {
    path: '/test/DepartmentTestClass',
    element: <DepartmentTestClassPage />,
    exact: true,
  },
  {
    path: '/test/TestItem',
    element: <TestItemPage />,
    exact: true,
  },
  {
    path: '/test/TstAmend',
    element: <TstAmendPage />,
    exact: true,
  },
  {
    path: '/test/WorkList',
    element: <WorkListPage />,
    exact: true,
  },
  {
    path: '/test/TestRequest',
    element: <TestRequestPage />,
    exact: true,
  },
  {
    path: '/test/TestResult',
    element: <TestResultPage />,
    exact: true,
  },
  {
    path: '/test/ExcelRequest',
    element: <ExcelRequestPage />,
    exact: true,
  },
  {
    path: '/test/LinkRequest',
    element: <LinkRequestPage />,
    exact: true,
  },
  {
    path: '/test/TestRequestSearch',
    element: <TestRequestSearchPage />,
    exact: true,
  },
  {
    path: '/test/CustItemSales',
    element: <CustItemSalesPage />,
    exact: true,
  },
  {
    path: '/test/PatientDeleteList',
    element: <PatientDeleteListPage />,
    exact: true,
  },
  {
    path: '/tst/LimsSendFailList',
    element: <LimsSendFailListPage />,
    exact: true,
  },
  {
    path: '/test/ConsentSearch',
    element: <ConsentSearchPage />,
    exact: true,
  },
  {
    path: '/test/TestManage',
    element: <TestManagePage />,
    exact: true,
  },
  // 청구수금
  {
    path: '/bill/CustomerBill',
    element: <CustomerBillPage />,
    exact: true,
  },
  {
    path: '/bill/OverseasBill',
    element: <OverseasBillPage />,
    exact: true,
  },
  {
    path: '/bill/CustomerTransaction',
    element: <CustomerTransactionPage />,
    exact: true,
  },
  {
    path: '/bill/Estimate',
    element: <EstimatePage />,
    exact: true,
  },
  {
    path: '/bill/RequestDetails',
    element: <RequestDetailsPage />,
    exact: true,
  },
  {
    path: '/bill/AgingAnalysis',
    element: <AgingAnalysisPage />,
    exact: true,
  },
  {
    path: '/bill/DailySales',
    element: <DailySalesPage />,
    exact: true,
  },
  {
    path: '/api/SalesTarget',
    element: <SalesTargetPage />,
    exact: true,
  },
  {
    path: '/bill/LabsClosingComparison',
    element: <LabsClosingComparisonPage />,
    exact: true,
  },
  // 매출
  {
    path: '/statistics/StatisticsDetail/:dashboardId',
    element: <StatisticsDetail />,
    exact: true,
  },
  // 통계
  {
    path: '/statistics/WorklistItemSearch',
    element: <WorklistItemSearchPage />,
    exact: true,
  },
  {
    path: '/statistics/ClinicalTestCode',
    element: <ClinicalTestCodePage />,
    exact: true,
  },
  {
    path: '/statistics/ChargeChangeApproval',
    element: <ChargeChangeApprovalPage />,
    exact: true,
  },
  {
    path: '/statistics/PatientTatAnalysis',
    element: <PatientTatAnalysisPage />,
    exact: true,
  },
]
export default routerPage
