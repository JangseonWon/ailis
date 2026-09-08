import { Header, Lnb, LoadingLayer } from '@components/index'
import useDevice from '@hooks/shared/useDevice'
import useLnb from '@hooks/shared/useLnb'
import { useGlobalStore } from '@store/useGlobalStore'
import { ConfirmDialog } from 'primereact/confirmdialog'
import { Outlet } from 'react-router-dom'

/**
 * Creates a default layout component.
 *
 * @function LayoutDefault
 * @returns {ReactElement} The default layout component.
 */
function LayoutDefault() {
  const { isMobile } = useDevice()
  const { isLnbExtend } = useLnb()
  const { isLoading } = useGlobalStore()
  return (
    <>
      <ConfirmDialog />
      {isLoading && <LoadingLayer />}
      <div className='cn-wrapper'>
        {/* Header s */}
        <Header />
        {/* Header e */}

        {/* Lnb s */}
        <Lnb />
        {/* Lnb e */}

        {/* cn-content-wrapper s */}
        <div
          className={`cn-content-wrapper min-h-screen bg-layout-bg px-4 pb-4 ${
            !isMobile && !isLnbExtend
              ? 'cn-content-wrapper-mini'
              : 'cn-content-wrapper-extend'
          }`}
        >
          {/* Outlet s */}
          <Outlet />
          {/* Outlet e */}
        </div>
        {/* cn-content-wrapper e */}
      </div>
    </>
  )
}

export default LayoutDefault
