import { Outlet } from 'react-router-dom'

import useDevice from '@hooks/useDevice'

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
      <div className='content-wrapper bg-white dark:bg-dark'>
        <Outlet />
      </div>
    </div>
  )
}

export default LayoutLanding
