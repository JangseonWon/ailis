import { classNames } from 'primereact/utils'
import type { BaseProps } from '@/types/common.ts'

type FormListProps = BaseProps & {
  col?: 1 | 2 | 3 | 4
}

const COL_CLASS_MAP: Record<NonNullable<FormListProps['col']>, string> = {
  1: '',
  2: 'grid-cols-2',
  3: 'grid-cols-3',
  4: 'grid-cols-4',
}

export default function FormList({ children, className, col = 1 }: FormListProps) {
  return (
    <div
      className={classNames(
        'grid gap-x-[30px] border-b border-dashed border-gray-110 py-[15px] first:pt-0 last:border-b-0 last:pb-0',
        COL_CLASS_MAP[col],
        className,
      )}
    >
      {children}
    </div>
  )
}
