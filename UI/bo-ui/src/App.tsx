import { useThemeStore } from '@/store/useThemeStore'
import { DialogComponentList } from '@components/shared/dialog'
import useAuthorization from '@hooks/shared/useAuthorization'
import { useEffect } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import Routers from './router'

const noAuthPathes = ['/login']

function App() {
  const { accountMe } = useAuthorization()
  const navigate = useNavigate()
  const { pathname } = useLocation()

  // 테마 store 초기화 (localStorage에 테마 저장)
  const { initThemeTypeCode } = useThemeStore()

  useEffect(() => {
    initThemeTypeCode()
  }, [])

  useEffect(() => {
    console.log('navigate 변경 감지로 권한 체크 로직이 실행됩니다.', navigate)

    if (!noAuthPathes.includes(pathname)) accountMe()
  }, [pathname])

  useEffect(() => {
    window.scrollTo(0, 0)
  }, [pathname])

  return (
    <>
      <div className='App md:min-w-[1280px]'>
        <Routers />
      </div>
      <DialogComponentList />
    </>
  )
}

export default App
