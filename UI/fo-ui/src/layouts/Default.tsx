import { Outlet } from 'react-router-dom'
import { Footer, Header } from '@/components'
import { ConfirmDialog } from 'primereact/confirmdialog'
import MemberNoticePopup from '@/components/notice/MemberNoticePopup'

function LayoutDefault() {
  return (
    <>
      <ConfirmDialog
        pt={{
          content: { className: 'rounded-none' },
          footer: { className: 'rounded-none' },
          rejectButton: { className: 'mr-2' },
        }}
      />
      <MemberNoticePopup />
      <div className='flex min-h-screen flex-col'>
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
