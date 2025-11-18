import { DialogComponentList } from '@components/dialog'
import { useEffect } from 'react'
import { useLocation } from 'react-router-dom'
import Routers from './router'

function App() {
  const { pathname } = useLocation()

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
