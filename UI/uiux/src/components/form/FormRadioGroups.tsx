import { RadioButton, RadioButtonProps } from 'primereact/radiobutton'
import { useState } from 'react'

export type InputData = {
  val: any
  txt: string
  isDisabled?: boolean
}

interface Props extends RadioButtonProps {
  inputData: InputData[]
}

function FormRadioGroups({
  name,
  className,
  inputData,
  disabled,
  defaultValue,
  ...other
}: Props) {
  const [ingredient, setIngredient] = useState(defaultValue)

  return (
    <div className={`${className} flex flex-wrap gap-8`}>
      {inputData?.map((item, idx) => (
        <label
          className={`${disabled || item.isDisabled ? 'cursor-not-allowed' : 'cursor-pointer'} flex items-center`}
          htmlFor={`${name}${item.val}`}
          key={idx}
        >
          <RadioButton
            checked={ingredient === item.val}
            disabled={disabled || item.isDisabled}
            inputId={`${name}${item.val}`}
            name={name}
            value={item.val}
            onChange={e => setIngredient(e.value)}
            {...other}
          />
          <span
            className={`${disabled || item.isDisabled ? 'text-gray-300' : 'text-gray-700'} ml-2`}
          >
            {item.txt}
          </span>
        </label>
      ))}
    </div>
  )
}

export default FormRadioGroups
