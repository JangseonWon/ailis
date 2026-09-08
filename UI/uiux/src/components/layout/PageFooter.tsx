import type { BaseProps } from '@/types/common'

export default function PageFooter({ children }: BaseProps) {
  return <div className='flex justify-center gap-2.5 pb-10 pt-5'>{children}</div>
}
