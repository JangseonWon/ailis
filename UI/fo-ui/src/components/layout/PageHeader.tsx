import type { BaseProps } from '@/types/common'
import { classNames } from 'primereact/utils'

export function PageHeader({ children, className }: BaseProps) {
  return (
    <div className='w-full bg-white'>
      <div className={classNames('mx-auto w-full max-w-[1440px] space-y-5 pb-5 pt-[30px] text-center', className)}>
        {children}
      </div>
    </div>
  )
}

export function PageTitle({ children, className }: BaseProps) {
  return <h2 className={classNames('text-2xl text-gray-30', className)}>{children}</h2>
}

export function PageSearch({ children, className }: BaseProps) {
  return (
    <div className={classNames('rounded-lg border border-gray-130 bg-gray-160 p-[14px]', className)}>
      <div className='mx-auto w-fit'>{children}</div>
    </div>
  )
}
