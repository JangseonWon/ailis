import { InputTextarea, InputTextareaProps } from 'primereact/inputtextarea'

function FormTextarea({ className, ...other }: InputTextareaProps) {
  return (
    <div className={`flex-1 ${className}`}>
      <InputTextarea {...other} />
    </div>
  )
}

export default FormTextarea
