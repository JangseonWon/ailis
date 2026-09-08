import { Button, type ButtonProps } from 'primereact/button'
import { classNames } from 'primereact/utils'

export type ButtonColor = 'primary' | 'secondary' | 'success' | 'danger'
export type ButtonSize = 'xs' | 's' | 'm' | 'l'

type PrimeSeverity = ButtonProps['severity']

export const COLOR_MAP: Record<ButtonColor, { severity?: PrimeSeverity; outlined?: boolean }> = {
  primary: {
    severity: undefined,
  },
  secondary: {
    severity: 'secondary',
    outlined: true,
  },
  success: {
    severity: 'success',
  },
  danger: {
    severity: 'danger',
  },
}

export const SIZE_CLASS_MAP: Record<ButtonSize, string> = {
  xs: 'h-7 px-2 text-xs',
  s: 'h-8 px-3 text-sm',
  m: 'h-10 px-4 text-base',
  l: 'h-12 px-5 text-lg',
}

interface BaseButtonProps {
  label: string
  color?: ButtonColor
  size?: ButtonSize
  loading?: boolean
  disabled?: boolean
  onClick?: () => void
  className?: string
}

export default function BaseButton({
  label,
  color = 'primary',
  size = 'm',
  loading = false,
  disabled = false,
  onClick,
  className,
}: BaseButtonProps) {
  const primeStyle = COLOR_MAP[color]

  return (
    <Button
      label={label}
      severity={primeStyle.severity}
      outlined={primeStyle.outlined}
      loading={loading}
      disabled={disabled}
      type='button'
      onClick={onClick}
      className={classNames(SIZE_CLASS_MAP[size], className)}
    />
  )
}
