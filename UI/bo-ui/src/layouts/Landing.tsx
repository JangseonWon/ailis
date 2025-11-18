import useDevice from '@hooks/shared/useDevice'
import { Outlet } from 'react-router-dom'

/**
 * Creates a default layout component.
 *
 * @function LayoutDefault
 * @returns {ReactElement} The default layout component.
 */
function LayoutLanding() {
  const { isMobile } = useDevice()
  return (
    <div className='wrapper'>
      <div className='content-wrapper dark:bg-dark bg-white'>
        <Outlet />
      </div>
    </div>
  )
}

export default LayoutLanding
