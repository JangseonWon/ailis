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
  ...props
}: FormRadio) {
  const [ingredient, setIngredient] = useState(defaultValue)

  return (
    <div className='flex gap-x-[30px]'>
      {radioItems?.map((data) => (
        <label htmlFor={data.key} key={data.key} className='flex cursor-pointer items-center gap-1'>
          <RadioButton
            {...props}
            checked={ingredient === data.key}
            inputId={data.key}
            name={name}
            value={data.key}
            onChange={(e) => setIngredient(e.value)}
          />
          <span className='text-sm text-gray-50'>{data.name}</span>
        </label>
      ))}
    </div>
  )
}

export default FormRadioGroups
