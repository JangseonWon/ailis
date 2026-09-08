import { InputText, type InputTextProps } from 'primereact/inputtext'
import { classNames } from 'primereact/utils'

export default function FormInput({ className, ...other }: InputTextProps) {
  return (
    <div className={classNames('flex-1', className)}>
      <InputText {...other} />
    </div>
  )
}
