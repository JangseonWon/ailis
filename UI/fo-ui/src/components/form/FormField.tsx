import type { ReactNode } from 'react'
import { classNames } from 'primereact/utils'

interface FormFieldProps {
  label?: ReactNode
  children?: ReactNode
  type?: 'row' | 'col'
  className?: string
  styleType?: 'required' | 'accent' | 'default'
}

export default function FormField({
  label,
  children,
  type = 'row',
  className,
  styleType,
}: FormFieldProps) {
  return (
    <div
      className={classNames(
        'flex',
        type === 'col' && 'flex-col',
        type === 'row' && 'items-center',
        styleType === 'required' && 'cn-field-style cn-field-style-required',
        styleType === 'accent' && 'cn-field-style cn-field-style-accent',
        styleType === 'default' && 'cn-field-style cn-field-style-default',
        className,
      )}
    >
      <div className='cn-label-wrap whitespace-nowrap'>
        <span className='cn-label text-sm text-gray-50'>{label}</span>
      </div>
      {children}
    </div>
  )
}
