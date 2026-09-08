import { Outlet } from 'react-router-dom'
import { Footer, Header } from '@/components'

function LayoutDefault() {
  return (
    <>
      <div className='flex min-h-screen min-w-[1480px] flex-col'>
        <Header />
        <main className='flex flex-1 flex-col'>
          <Outlet />
        </main>
        <Footer />
      </div>
    </>
  )
}

export default LayoutDefault
