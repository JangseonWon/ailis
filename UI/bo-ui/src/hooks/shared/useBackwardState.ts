import { useEffect, useRef, useState } from 'react'
import { useNavigationType } from 'react-router-dom'

function useBackwardState(
  path: string,
  handleRestore: (searchVal: string) => void
) {
  const [searchParams, setSearchParams] = useState(
    () => sessionStorage.getItem(`${path}_search_info`) ?? ''
  )
  const isBack = useRef(false)

  const navigationType = useNavigationType()
  useEffect(() => {
    if (navigationType === 'POP') {
      if (searchParams) {
        isBack.current = true
        handleRestore(searchParams)
      }
    } else {
      // 뒤로가기가 아닌, 페이지 이동으로 진입 시에는 기존에 sessionStorage에 기록된 값이 있을 수 있으므로 removeItem 호출
      sessionStorage.removeItem(`${path}_search_info`)
      setSearchParams('')
    }
  }, [navigationType])

  // const setSearch = useCallback(() => {
  //   setSearchParams(prev => {
  //     sessionStorage.setItem(`${path}_search_info`, searchParams)
  //     return val
  //   })
  // }, [searchParams])

  return {
    setSearch(val: string) {
      setSearchParams(prev => {
        sessionStorage.setItem(`${path}_search_info`, val)
        return val
      })
    },
    isBack,
  }
}

export default useBackwardState
