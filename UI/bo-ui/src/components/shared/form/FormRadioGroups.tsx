import {
  RadioButton,
  type RadioButtonChangeEvent,
  type RadioButtonProps,
} from 'primereact/radiobutton'
import { useState } from 'react'

export type InputData = {
  val: any
  txt: string
  isDisabled?: boolean
}

interface FormRadioGroupsProps
  extends Omit<RadioButtonProps, 'value' | 'onChange' | 'checked'> {
  name: string
  inputData: InputData[]
  value?: any
  defaultValue?: any
  onChange?: (e: RadioButtonChangeEvent) => void
  isLabelReverse?: boolean
}

function FormRadioGroups({
  name,
  className,
  inputData,
  disabled,
  value,
  defaultValue,
  onChange,
  isLabelReverse,
  ...other
}: FormRadioGroupsProps) {
  const [internalValue, setInternalValue] = useState<any | undefined>(
    defaultValue
  )

  // Controlled인 경우 외부 value 사용, 아니면 내부 state 사용
  const currentValue = value !== undefined ? value : internalValue

  const handleChange = (e: RadioButtonChangeEvent) => {
    // 내부 state 업데이트 (Uncontrolled 모드)
    if (value === undefined) {
      setInternalValue(e.value)
    }
    // 외부 onChange 호출 (Controlled/Uncontrolled 모두)
    onChange?.(e)
  }

  return (
    <div
      className={`${className ?? ''} flex flex-wrap gap-8`}
      role='radiogroup'
    >
      {inputData?.map((item, idx) => {
        const id = `${name}-${String(item.val)}-${idx}`
        const isItemDisabled = disabled || item.isDisabled
        const checked = currentValue === item.val

        return (
          <label
            className={`${disabled || item.isDisabled ? 'cursor-not-allowed' : 'cursor-pointer'} ${isLabelReverse && 'flex-row-reverse'} flex items-center gap-2`}
            htmlFor={id}
            key={id}
          >
            <RadioButton
              {...other}
              inputId={id}
              name={name}
              value={item.val}
              disabled={isItemDisabled}
              onChange={handleChange}
              checked={checked}
            />
            <span
              className={`${disabled || item.isDisabled ? 'text-gray-300' : 'text-gray-700'}`}
            >
              {item.txt}
            </span>
          </label>
        )
      })}
    </div>
  )
}

export default FormRadioGroups
