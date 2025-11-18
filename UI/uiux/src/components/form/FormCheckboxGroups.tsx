import { Checkbox, CheckboxChangeEvent } from 'primereact/checkbox'
import { InputHTMLAttributes, useState } from 'react'

export type InputData = {
  txt: any
  val: string
  isDisabled?: boolean
}

interface Props extends InputHTMLAttributes<HTMLInputElement> {
  inputData: InputData[]
  isFnAll?: boolean
  isGrid?: boolean
}

function FormCheckboxGroups({
  id,
  className,
  isFnAll,
  isGrid,
  inputData,
  disabled,
  ...other
}: Props) {
  const [selectedCategories, setSelectedCategories] = useState<InputData[]>([])

  const onCategoryChange = (e: CheckboxChangeEvent) => {
    let _selectedCategories = [...selectedCategories]

    if (e.checked) _selectedCategories.push(e.value)
    else
      _selectedCategories = _selectedCategories.filter(
        category => category.val !== e.value.val
      )

    setSelectedCategories(_selectedCategories)
  }

  const onSelectAllChange = (e: CheckboxChangeEvent) => {
    if (e.checked) {
      setSelectedCategories([...inputData])
    } else {
      setSelectedCategories([])
    }
  }

  const isAllSelected =
    selectedCategories.length === inputData.length && inputData.length > 0

  return isGrid ? (
    <div className={`${className} flex flex-1 items-center`}>
      {/* 전체 선택 */}
      <div className='basis-1/6'>
        {isFnAll && (
          <label
            className={`${disabled ? 'cursor-not-allowed' : 'cursor-pointer'} p-4`}
            htmlFor={`${id}-select-all`}
          >
            <Checkbox
              checked={isAllSelected}
              disabled={disabled}
              inputId={`${id}-select-all`}
              name='selectAll'
              onChange={onSelectAllChange}
            />
            <span
              className={`${disabled ? 'text-gray-300' : 'text-gray-700'} ml-2`}
            >
              전체
            </span>
          </label>
        )}
      </div>
      {/* 체크박스 데이터 */}
      <div className='grid flex-1 grid-cols-5 gap-y-12'>
        {inputData.map(data => (
          <div key={data.val}>
            <label
              className={`${disabled || data.isDisabled ? 'cursor-not-allowed' : 'cursor-pointer'} p-4`}
              htmlFor={id + data.val}
            >
              <Checkbox
                {...other}
                checked={selectedCategories.some(item => item.val === data.val)}
                disabled={disabled || data.isDisabled}
                inputId={id + data.val}
                value={data}
                onChange={onCategoryChange}
              />
              <span
                className={`${disabled || data.isDisabled ? 'text-gray-300' : 'text-gray-700'} ml-2`}
              >
                {data.txt}
              </span>
            </label>
          </div>
        ))}
      </div>
    </div>
  ) : (
    <div className={`${className} flex flex-wrap gap-8`}>
      {/* 전체 선택 */}
      {isFnAll && (
        <label
          className={`${disabled ? 'cursor-not-allowed' : 'cursor-pointer'} flex items-center`}
          htmlFor={`${id}-select-all`}
        >
          <Checkbox
            checked={isAllSelected}
            disabled={disabled}
            inputId={`${id}-select-all`}
            name='selectAll'
            onChange={onSelectAllChange}
          />
          <span
            className={`${disabled ? 'text-gray-300' : 'text-gray-700'} ml-2`}
          >
            전체
          </span>
        </label>
      )}
      {/* 체크박스 데이터 */}
      {inputData.map(data => (
        <label
          className={`${disabled || data.isDisabled ? 'cursor-not-allowed' : 'cursor-pointer'} flex items-center`}
          htmlFor={id + data.val}
          key={data.val}
        >
          <Checkbox
            {...other}
            checked={selectedCategories.some(item => item.val === data.val)}
            disabled={disabled || data.isDisabled}
            inputId={id + data.val}
            value={data}
            onChange={onCategoryChange}
          />
          <span
            className={`${disabled || data.isDisabled ? 'text-gray-300' : 'text-gray-700'} ml-2`}
          >
            {data.txt}
          </span>
        </label>
      ))}
    </div>
  )
}

export default FormCheckboxGroups
