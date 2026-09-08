import TestItem from '../page/TestItem.tsx'
import TestRequest from '../page/TestRequest'
import TestRequestDetail from '../page/TestRequestDetail'
import TestRequestForm from '../page/TestRequestForm'
import TestExcelUpload from '../page/TestExcelUpload'
import TestResult from '../page/TestResult'
import Notice from '../page/Notice'
import NoticeDetail from '../page/NoticeDetail'
import PrivateRoute from './PrivateRoute'
import { Navigate } from 'react-router-dom'

const routerPage = [
  {
    path: '/',
    element: <Navigate to='/TestRequest' replace />,
    exact: true,
  },
  {
    path: '/TestRequest',
    element: <PrivateRoute><TestRequest /></PrivateRoute>,
    exact: true,
  },
  {
    // 검사편람조회: 메뉴에서는 숨김 처리, 직접 URL 접근은 유지
    path: '/TestManual',
    element: <TestItem />,
    exact: true,
  },
  {
    path: '/TestRequestDetail/:patientId',
    element: <PrivateRoute><TestRequestDetail /></PrivateRoute>,
    exact: true,
  },
  {
    path: '/TestRequestForm/:patientId',
    element: <PrivateRoute><TestRequestForm /></PrivateRoute>,
    exact: true,
  },
  {
    path: '/TestRequestForm',
    element: <PrivateRoute><TestRequestForm /></PrivateRoute>,
    exact: true,
  },
  {
    path: '/TestExcelUpload',
    element: <PrivateRoute><TestExcelUpload /></PrivateRoute>,
    exact: true,
  },
  {
    path: '/TestResult',
    element: <PrivateRoute><TestResult /></PrivateRoute>,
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
]

export default routerPage
