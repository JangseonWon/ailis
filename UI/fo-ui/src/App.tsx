import { useEffect } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { useTranslation } from 'react-i18next'
import { locale } from 'primereact/api'
import Routers from './router'
import authService from '@/core/services/auth.service'
import { useAuthStore } from '@/store/useAuthStore'
import { setGlobalNavigate } from '@/utils/navigationRef'
import { DialogComponentList } from '@/components/dialog'

function App() {
  const { pathname } = useLocation()
  const navigate = useNavigate()
  const isLogin = useAuthStore(state => state.isLogin)
  const clearUser = useAuthStore(state => state.clearUser)
  const { i18n } = useTranslation()

  useEffect(() => {
    setGlobalNavigate(navigate)
  }, [navigate])

  useEffect(() => {
    locale(i18n.language === 'ko' ? 'ko' : 'en')
  }, [i18n.language])

  // 페이지 이동시 스크롤 상단으로 이동
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [pathname])

  // 앱 시작 시 쿠키 유효성 검증 - 만료 또는 쿠키 없으면 즉시 로그아웃
  useEffect(() => {
    if (isLogin) {
      authService.getTokenTimeLeft()
        .then(({ data }) => {
          if (data <= 0) {
            clearUser()
          }
        })
        .catch(() => {
          // 401은 axios 인터셉터(handleSessionExpired)가 전역으로 처리하므로 여기서는 아무것도 하지 않는다.
          // (중복 호출 시 다이얼로그 토글이 열자마자 닫혀버림)
        })
    }
  }, [])

  return (
    <>
      <DialogComponentList />
      <Routers />
    </>
  )
}

export default App
