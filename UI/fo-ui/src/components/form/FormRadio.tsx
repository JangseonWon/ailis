import { RadioButton, type RadioButtonProps } from 'primereact/radiobutton'
import { useState } from 'react'

export type RadioItem = {
  name: string
  key: string
}

interface FormRadio extends RadioButtonProps {
  radioItems: RadioItem[]
}

function FormRadioGroups({
  name,
  className,
  radioItems,
  disabled,
  defaultValue,
  value: externalValue,
  onChange: externalOnChange,
  ...props
}: FormRadio) {
  const [ingredient, setIngredient] = useState(defaultValue)

  const isControlled = externalValue !== undefined
  const currentValue = isControlled ? externalValue : ingredient

  return (
    <div className='flex gap-x-[30px]'>
      {radioItems?.map((data) => (
        <label htmlFor={data.key} key={data.key} className='flex cursor-pointer items-center gap-1'>
          <RadioButton
            {...props}
            checked={currentValue === data.key}
            inputId={data.key}
            name={name}
            value={data.key}
            onChange={(e) => {
              if (!isControlled) setIngredient(e.value)
              externalOnChange?.(e)
            }}
          />
          <span className='text-sm text-gray-50'>{data.name}</span>
        </label>
      ))}
    </div>
  )
}

export default FormRadioGroups
