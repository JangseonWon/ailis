import { Dropdown, type DropdownChangeEvent, type DropdownProps } from 'primereact/dropdown'
import { useState } from 'react'
import { classNames } from 'primereact/utils'

interface FormSelectProps extends Omit<DropdownProps, 'onChange'> {
  onChange?: (e: DropdownChangeEvent) => void
}

export default function FormSelect({ className, ...other }: FormSelectProps) {
  const [selected, setSelected] = useState({ name: '전체', code: 'value' })
  const tempData = [
    { name: '전체', code: 'value' },
    { name: '선택1', code: 'value1' },
    { name: '선택2', code: 'value2' },
  ]
  return (
    <div className={classNames('min-w-0 flex-1', className)}>
      <Dropdown
        {...other}
        optionLabel='name'
        value={selected}
        onChange={(e) => setSelected(e.value)}
        options={tempData}
        checkmark
      />
    </div>
  )
}
