import type { BaseProps } from '@/types/common'
import { classNames } from 'primereact/utils'

export default function PageContent({ children, className }: BaseProps) {
  return (
    <div className='flex-1 bg-gray-140'>
      <div className={classNames('mx-auto max-w-[1920px] p-5', className)}>{children}</div>
    </div>
  )
}
