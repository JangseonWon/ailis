import { IconChevronDown, IconChevronUp } from '@components/shared/icons'
import React from 'react'

interface Props {
  isAccrdToggle: boolean
  handleClick: (params?: any) => void
  txtVisible?: string
  txtHidden?: string
}

function StateToggleBtn({
  isAccrdToggle,
  handleClick,
  txtVisible = '펼치기',
  txtHidden = '접기',
}: Props) {
  return (
    <button
      className='flex items-center gap-[8px] text-tertiary'
      onClick={() => handleClick(!isAccrdToggle)}
    >
      {isAccrdToggle ? (
        <>
          {txtHidden}
          <IconChevronUp />
        </>
      ) : (
        <>
          {txtVisible}
          <IconChevronDown />
        </>
      )}
    </button>
  )
}

export default StateToggleBtn
