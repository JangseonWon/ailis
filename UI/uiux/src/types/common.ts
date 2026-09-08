import type { HTMLAttributes, ReactNode } from 'react'
import type { DialogProps } from 'primereact/dialog'

export type BaseProps = {
  children?: ReactNode
} & HTMLAttributes<HTMLDivElement>

export type DlgProps = Omit<DialogProps, 'visible' | 'onHide'> & {
  visible: boolean
  setVisible: (value: boolean) => void
}
