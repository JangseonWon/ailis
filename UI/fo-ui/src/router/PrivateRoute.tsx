import { useAuthStore } from '@/store/useAuthStore'
import { Navigate, useLocation } from 'react-router-dom'

export default function PrivateRoute({ children }: { children: React.ReactNode }) {
  const isLogin = useAuthStore((state) => state.isLogin)
  const location = useLocation()

  if (!isLogin) {
    return <Navigate to='/login' state={{ returnUrl: location.pathname }} replace />
  }

  return <>{children}</>
}
