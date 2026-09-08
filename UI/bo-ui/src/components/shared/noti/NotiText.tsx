import { IconBan, IconExclamationCircle } from '@components/shared/icons'
import React from 'react'

interface Props {
  children?: React.ReactNode
  type?: 'default' | 'noti' | 'error'
  className?: string
}

function NotiText({ children, type = 'default', className }: Props) {
  return (
    <p className={`flex items-center gap-x-[4px] ${className}`}>
      {type === 'default' && (
        <>
          <IconExclamationCircle className='text-gray-900' size={18} />
          <span className='text-gray-900'>{children}</span>
        </>
      )}
      {type === 'noti' && (
        <>
          <IconExclamationCircle className='text-noti-200' size={18} />
          <span className='text-noti-200'>{children}</span>
        </>
      )}
      {type === 'error' && (
        <>
          <IconBan className='text-error-200' size={18} />
          <span className='text-error-200'>{children}</span>
        </>
      )}
    </p>
  )
}

export default NotiText
