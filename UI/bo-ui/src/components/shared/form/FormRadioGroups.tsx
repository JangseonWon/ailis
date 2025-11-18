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
}

function FormRadioGroups({
  name,
  className,
  inputData,
  disabled,
  value,
  defaultValue,
  onChange,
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
            className={`${disabled || item.isDisabled ? 'cursor-not-allowed' : 'cursor-pointer'} flex items-center`}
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
              className={`${isItemDisabled ? 'text-gray-300' : 'text-gray-700'} ml-2`}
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
