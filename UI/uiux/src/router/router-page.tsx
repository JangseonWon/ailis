import TestManual from '../page/TestManual'
import TestRequest from '../page/TestRequest'
import TestRequestEN from '../page/TestRequestEN'
import TestRequestDetail from '../page/TestRequestDetail'
import TestRequestDetailEN from '../page/TestRequestDetailEN'
import TestRequestForm from '../page/TestRequestForm'
import TestRequestFormEN from '../page/TestRequestFormEN'
import TestExcelUpload from '../page/TestExcelUpload'
import TestResult from '../page/TestResult'
import Notice from '../page/Notice'
import NoticeDetail from '../page/NoticeDetail'
import Settings from '../page/Settings'
import Hospital from '../page/Hospital'

const routerPage = [
  {
    path: '/',
    element: <TestManual />,
    exact: true,
  },
  {
    path: '/TestRequest',
    element: <TestRequest />,
    exact: true,
  },
  {
    path: '/TestRequestDetail',
    element: <TestRequestDetail />,
    exact: true,
  },
  {
    path: '/TestRequestForm',
    element: <TestRequestForm />,
    exact: true,
  },
  {
    path: '/TestRequestEN',
    element: <TestRequestEN />,
    exact: true,
  },
  {
    path: '/TestRequestDetailEN',
    element: <TestRequestDetailEN />,
    exact: true,
  },
  {
    path: '/TestRequestFormEN',
    element: <TestRequestFormEN />,
    exact: true,
  },
  {
    path: '/TestExcelUpload',
    element: <TestExcelUpload />,
    exact: true,
  },
  {
    path: '/TestResult',
    element: <TestResult />,
    exact: true,
  },
  {
    path: '/Notice',
    element: <Notice />,
    exact: true,
  },
  {
    path: '/NoticeDetail',
    element: <NoticeDetail />,
    exact: true,
  },
  {
    path: '/Settings',
    element: <Settings />,
    exact: true,
  },
  {
    path: '/Hospital',
    element: <Hospital />,
    exact: true,
  },
]

export default routerPage
