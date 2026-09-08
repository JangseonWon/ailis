import OverseasInvoicePrint from '@pages/bill/OverseasInvoicePrint'
import Print from '@pages/bill/Print'
import LoginPage from '@pages/login/Login'

const routerLanding = [
  {
    path: '/Login',
    element: <LoginPage />,
    exact: true,
  },
  {
    path: '/bill/Print',
    element: <Print />,
    exact: true,
  },
  {
    path: '/bill/OverseasInvoicePrint',
    element: <OverseasInvoicePrint />,
    exact: true,
  },
]

export default routerLanding
