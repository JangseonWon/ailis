import { IconProps } from '@components/shared/icons'
import React from 'react'

function Minus({ size = 24, className }: IconProps) {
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
        d='M5 12h14'
        stroke='currentColor'
        strokeLinecap='round'
        strokeLinejoin='round'
        strokeWidth='2'
      />
    </svg>
  )
}

export default Minus
