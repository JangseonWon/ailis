import { IconProps } from '@components/shared/icons/index'
import React from 'react'

function CashRegister({ size = 24, className }: IconProps) {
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
        d='M5 21H19'
        stroke='#111111'
        strokeWidth='1.5'
        strokeLinecap='round'
        strokeLinejoin='round'
      />
      <path
        d='M6 18H8'
        stroke='#111111'
        strokeWidth='1.5'
        strokeLinecap='round'
        strokeLinejoin='round'
      />
      <path
        d='M7 18V21'
        stroke='#111111'
        strokeWidth='1.5'
        strokeLinecap='round'
        strokeLinejoin='round'
      />
      <path
        d='M9 11L12 14L18 8L15 5L9 11Z'
        stroke='#111111'
        strokeWidth='1.5'
        strokeLinecap='round'
        strokeLinejoin='round'
      />
      <path
        d='M10.5 12.5L9 14'
        stroke='#111111'
        strokeWidth='1.5'
        strokeLinecap='round'
        strokeLinejoin='round'
      />
      <path
        d='M17 3L20 6'
        stroke='#111111'
        strokeWidth='1.5'
        strokeLinecap='round'
        strokeLinejoin='round'
      />
      <path
        d='M12 21C13.247 21.0001 14.4631 20.6116 15.4791 19.8887C16.4952 19.1657 17.2607 18.1441 17.6693 16.9659C18.0779 15.7878 18.1093 14.5115 17.759 13.3147C17.4088 12.1179 16.6943 11.06 15.715 10.288'
        stroke='#111111'
        strokeWidth='1.5'
        strokeLinecap='round'
        strokeLinejoin='round'
      />
    </svg>
  )
}

export default CashRegister
