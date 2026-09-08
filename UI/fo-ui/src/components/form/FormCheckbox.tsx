import { useState } from 'react'
import { Checkbox, type CheckboxChangeEvent, type CheckboxProps } from 'primereact/checkbox'

interface CheckItem {
  name: string
  key: string
}

interface FormCheckboxProps extends Omit<CheckboxProps, 'value' | 'onChange' | 'checked'> {
  checkItems: CheckItem[]
}

export default function FormCheckbox({ checkItems, ...props }: FormCheckboxProps) {
  const [selectedCategories, setSelectedCategories] = useState<CheckItem[]>([])

  const onCategoryChange = (e: CheckboxChangeEvent) => {
    let _selectedCategories = [...selectedCategories]

    if (e.checked) _selectedCategories.push(e.value)
    else
      _selectedCategories = _selectedCategories.filter((category) => category.key !== e.value.key)

    setSelectedCategories(_selectedCategories)
  }

  return (
    <div className='flex gap-x-[30px]'>
      {checkItems.map((data) => {
        return (
          <label
            htmlFor={data.key}
            key={data.key}
            className='flex cursor-pointer items-center gap-1'
          >
            <Checkbox
              {...props}
              inputId={data.key}
              value={data}
              onChange={onCategoryChange}
              checked={selectedCategories.some((item) => data.key === item.key)}
            />
            <span className='text-sm text-gray-50'>{data.name}</span>
          </label>
        )
      })}
    </div>
  )
}
