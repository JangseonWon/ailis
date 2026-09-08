import { useEffect, useState } from 'react'

const useDevice = () => {
  const [screenW, setScreenW] = useState(window.innerWidth)

  const handleResize = () => {
    setScreenW(window.innerWidth)
  }

  useEffect(() => {
    window.addEventListener('resize', handleResize)

    return () => {
      window.removeEventListener('resize', handleResize)
    }
  }, [])

  const isDesktop = screenW >= 1024
  const isTablet = screenW >= 768 && screenW < 1024
  const isMobile = screenW < 768

  return {
    isDesktop,
    isMobile,
    isTablet,
  }
}

export default useDevice
