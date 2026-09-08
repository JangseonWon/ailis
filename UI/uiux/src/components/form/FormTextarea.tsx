import { InputTextarea, type InputTextareaProps } from 'primereact/inputtextarea'
import { classNames } from 'primereact/utils'

export default function FormTextarea({ className, ...other }: InputTextareaProps) {
  return (
    <div className={classNames('flex-1', className)}>
      <InputTextarea {...other} />
    </div>
  )
}
