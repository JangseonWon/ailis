import { IconProps } from '@components/shared/icons/index'
import React from 'react'

function Clock({ size = 24, className }: IconProps) {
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
        d='M12 8v4l3 3m6-3a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z'
        stroke='currentColor'
        strokeLinecap='round'
        strokeLinejoin='round'
        strokeWidth='2'
      />
    </svg>
  )
}

export default Clock
