import { IconProps } from '@components/shared/icons'
import React from 'react'

function Plus({ size = 16, width = 2, className }: IconProps) {
  return (
    <svg
      aria-hidden='true'
      className={`text-gray-750 ${className}`}
      fill='none'
      height={`${size}px`}
      viewBox='0 0 24 24'
      width={`${size}px`}
      xmlns='http://www.w3.org/2000/svg'
    >
      <path
        d='M5 12h14m-7 7V5'
        stroke='currentColor'
        strokeLinecap='round'
        strokeLinejoin='round'
        strokeWidth={width}
      />
    </svg>
  )
}

export default Plus
