import { IconProps } from '@components/shared/icons/index'
import React from 'react'

function Close({ size = 24, className, width = 1.5 }: IconProps) {
  return (
    <svg
      aria-hidden='true'
      className={className}
      fill='none'
      height={`${size}px`}
      viewBox='0 0 24 24'
      width={`${size}px`}
      xmlns='http://www.w3.org/2000/svg'
    >
      <path
        d='M6 18 17.94 6M18 18 6.06 6'
        stroke='currentColor'
        strokeLinecap='round'
        strokeLinejoin='round'
        strokeWidth={width}
      />
    </svg>
  )
}

export default Close
