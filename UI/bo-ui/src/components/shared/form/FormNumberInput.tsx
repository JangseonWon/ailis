import { InputText, InputTextProps } from 'primereact/inputtext';
import React, { useMemo } from 'react'


interface Props extends InputTextProps {
  enterAction?: (params?: any) => void | Promise<void>
  isAmount?: boolean | undefined
  tooltipText?: string
}

const FormNumberInput = React.forwardRef<HTMLInputElement, Props>(
  ({ size, className, enterAction, isAmount, value, onChange, tooltipText, ...other }, ref) => {

    const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
      if (isAmount)
        e.target.value = (e.target.value as string).split(',').join('') || '0'
      if (Number.isNaN(Number(e.target.value))) return
      if (onChange) onChange(e)
    }

    const modifiedValue = useMemo(() => {
      // 숫자를 천 단위로 쉼표를 추가하여 문자열로 변환
      if (isAmount && value !== undefined) {
        const amount = Number(value as string)
        return amount.toLocaleString()
      }
      if (value === undefined) return ''
      return value
    }, [value])

    return (
      <div className={`flex-1 ${className}`}>
        <InputText
          ref={ref}
          value={modifiedValue}
          onChange={handleChange}
          tooltip={tooltipText}
          onKeyDown={(e: any) => {
            if (e.key === 'Enter') {
              e.preventDefault()
              if (enterAction) {
                enterAction()
              }
              if (e.key.match(/[^0-9]/g)) {
                e.target.value = e.target.value.replace(/[^0-9]/g, '')
              }
            }
          }}
          {...other} />
      </div>
    )
  }
)

FormNumberInput.displayName = 'FormNumberInput'

export default FormNumberInput
