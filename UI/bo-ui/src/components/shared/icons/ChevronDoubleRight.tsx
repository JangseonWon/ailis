import { IconProps } from '@components/shared/icons'
import React from 'react'

function ChevronDoubleRight({ size = 14, className }: IconProps) {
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
        d='m7 16 4-4-4-4m6 8 4-4-4-4'
        stroke='currentColor'
        strokeLinecap='round'
        strokeLinejoin='round'
        strokeWidth='2'
      />
    </svg>
  )
}

export default ChevronDoubleRight
