import type { BaseProps } from '@/types/common'
import { classNames } from 'primereact/utils'

export function PageHeader({ children }: BaseProps) {
  return (
    <div className='w-full bg-white'>
      <div className='mx-auto w-full max-w-[1440px] space-y-5 pb-5 pt-[30px] text-center'>
        {children}
      </div>
    </div>
  )
}

export function PageTitle({ children, className }: BaseProps) {
  return <h2 className={classNames('text-2xl text-gray-30', className)}>{children}</h2>
}

export function PageSearch({ children }: BaseProps) {
  return (
    <div className='rounded-lg border border-gray-130 bg-gray-160 p-[14px]'>
      <div className='mx-auto w-fit'>{children}</div>
    </div>
  )
}
