import type { BaseProps } from '@/types/common'
import { classNames } from 'primereact/utils'

export default function FormText({ children, className }: BaseProps) {
  return <div className={classNames('pl-2 font-normal text-gray-50', className)}>{children}</div>
}
