import {
  Dropdown,
  DropdownChangeEvent,
  DropdownProps,
} from 'primereact/dropdown'

interface Props extends Omit<DropdownProps, 'onChange'> {
  onChange?: (e: DropdownChangeEvent) => void
}

function FormSelect({
  className = 'w-full',
  options,
  onChange,
  value,
  optionLabel = 'code',
  ...other
}: Props) {
  return (
    <div className={`flex-1 ${className}`}>
      <Dropdown
        {...other}
        optionLabel={optionLabel}
        options={options}
        value={value}
        onChange={onChange}
      />
    </div>
  )
}

export default FormSelect
