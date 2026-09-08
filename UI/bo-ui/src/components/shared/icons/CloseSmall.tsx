import { IconProps } from '@components/shared/icons/index'
import React from 'react'

function CloseSmall({ size = 24, className }: IconProps) {
  return (
    <svg
      className={className}
      fill='currentColor'
      height={`${size}px`}
      viewBox='0 -960 960 960'
      width={`${size}px`}
      xmlns='http://www.w3.org/2000/svg'
    >
      <path
        d='m335.67-292.85-42.82-42.53L437.18-480 292.85-623.62l42.82-42.53L480-521.92l143.33-144.23 42.82 42.53L521.82-480l144.33 144.62-42.82 42.53L480-437.08 335.67-292.85Z'
        stroke='currentColor'
      />
    </svg>
  )
}

export default CloseSmall
