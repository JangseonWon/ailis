import { InputText, type InputTextProps } from 'primereact/inputtext'
import { classNames } from 'primereact/utils'

interface FormInputProps extends InputTextProps {
  inputClassName?: string
}

export default function FormInput({ className, inputClassName, ...other }: FormInputProps) {
  return (
    <div className={classNames('flex-1', className)}>
      <InputText className={inputClassName} {...other} />
    </div>
  )
}
