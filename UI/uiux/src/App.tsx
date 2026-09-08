import { useEffect } from 'react'
import { useLocation } from 'react-router-dom'
import Routers from './router'

function App() {
  const { pathname } = useLocation()

  // 페이지 이동시 스크롤 상단으로 이동
  useEffect(() => {
    window.scrollTo(0, 0)
  }, [pathname])

  return (
    <>
      <Routers />
    </>
  )
}

export default App
