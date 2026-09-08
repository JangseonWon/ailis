import type { BaseProps } from '@/types/common.ts'
import { classNames } from 'primereact/utils'

export default function ContentTitle({ children, className }: BaseProps) {
  return (
    <h3
      className={classNames(
        'relative pl-[11px] text-xl text-blue-50 before:absolute before:left-0 before:top-1/2 before:h-[1px] before:w-[6px] before:-translate-y-1/2 before:bg-blue-50',
        className,
      )}
    >
      {children}
    </h3>
  )
}
