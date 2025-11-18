import { useDispatch, useSelector } from 'react-redux'

import { ReducerType } from '@store/rootReducer'
import { toggleLnb } from '@store/slices/globalStore.slice'

const useLnb = () => {
  const dispatch = useDispatch()
  const { isLnbExtend } = useSelector(
    (state: ReducerType) => state.globalStore.value
  )

  const handleToggleLnb = () => {
    dispatch(toggleLnb())
  }

  return {
    isLnbExtend,
    toggleLnb: handleToggleLnb,
  }
}

export default useLnb
