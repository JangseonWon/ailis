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
        d='M5 18H19M5 18V21H19V18M5 18L6 9H18L19 18M16 6V9M12 6V9M10 3H18V6H10V3ZM9 12H9.01V12.01H9V12ZM12 12H12.01V12.01H12V12ZM15 12H15.01V12.01H15V12ZM9 15H9.01V15.01H9V15ZM12 15H12.01V15.01H12V15ZM15 15H15.01V15.01H15V15Z'
        stroke='currentColor'
        strokeLinecap='round'
        strokeLinejoin='round'
        strokeWidth='1.5'
      />
    </svg>
  )
}

export default CashRegister
