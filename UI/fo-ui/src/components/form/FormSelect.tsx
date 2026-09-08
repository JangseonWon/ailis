import { Dropdown, type DropdownChangeEvent, type DropdownProps } from 'primereact/dropdown'
import { classNames } from 'primereact/utils'

interface FormSelectProps extends Omit<DropdownProps, 'onChange'> {
  onChange?: (e: DropdownChangeEvent) => void
}

export default function FormSelect({ className, ...other }: FormSelectProps) {
  return (
    <div className={classNames('min-w-0 flex-1', className)}>
      <Dropdown
        {...other}
        optionLabel={other.optionLabel ?? 'label'}
        optionValue={other.optionValue ?? 'value'}
        checkmark
      />
    </div>
  )
}
