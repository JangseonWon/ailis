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
  options = [
    { name: 'value00', code: '전체' },
    { name: 'value01', code: '선택1' },
    { name: 'value02', code: '선택2' },
  ],
  onChange,
  value = { name: 'value00', code: '전체' },
  ...other
}: Props) {
  return (
    <div className={`flex-1 ${className}`}>
      <Dropdown
        {...other}
        optionLabel='code'
        options={options}
        value={value}
        onChange={onChange}
      />
    </div>
  )
}

export default FormSelect
