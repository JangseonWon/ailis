import { InputText, InputTextProps } from 'primereact/inputtext'

function FormInput({ size, className, ...other }: InputTextProps) {
  return (
    <div className={`flex-1 ${className}`}>
      <InputText {...other} />
    </div>
  )
}

export default FormInput
