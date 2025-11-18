import { IconProps } from '@components/shared/icons'
import React from 'react'

function Ban({ size = 18, className }: IconProps) {
  return (
    <svg
      aria-hidden='true'
      className={className || ''}
      fill='none'
      height={`${size}px`}
      viewBox='0 0 24 24'
      width={`${size}px`}
      xmlns='http://www.w3.org/2000/svg'
    >
      <path
        d='m6 6 12 12m3-6a9 9 0 1 1-18 0 9 9 0 0 1 18 0Z'
        stroke='currentColor'
        strokeLinecap='round'
        strokeWidth='2'
      />
    </svg>
  )
}

export default Ban
