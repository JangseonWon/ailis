import { Checkbox, CheckboxChangeEvent } from 'primereact/checkbox'
import { InputHTMLAttributes } from 'react'

export type InputData = {
  txt?: any
  val: string
  isDisabled?: boolean
}

interface Props
  extends Omit<InputHTMLAttributes<HTMLInputElement>, 'value' | 'onChange'> {
  inputData: InputData[]
  isFnAll?: boolean
  isGrid?: boolean
  value?: string[]
  onChange?: (e: {
    originalEvent: CheckboxChangeEvent
    value: string[]
  }) => void
  isLabelReverse?: boolean
}

function FormCheckboxGroups({
  id,
  className,
  isFnAll,
  isGrid,
  inputData,
  disabled,
  value = [], // Default to empty array if not provided
  onChange,
  isLabelReverse,
  ...other
}: Props) {
  const onCategoryChange = (e: CheckboxChangeEvent) => {
    if (!onChange) return

    const selectedValues = [...value]
    const targetValue = e.value.val

    if (e.checked) {
      selectedValues.push(targetValue)
    } else {
      const index = selectedValues.indexOf(targetValue)
      if (index > -1) {
        selectedValues.splice(index, 1)
      }
    }
    onChange({ originalEvent: e, value: selectedValues })
  }

  const onSelectAllChange = (e: CheckboxChangeEvent) => {
    if (!onChange) return

    let selectedValues: string[] = []
    if (e.checked) {
      selectedValues = inputData.map(item => item.val)
    }

    onChange({ originalEvent: e, value: selectedValues })
  }

  const isAllSelected =
    value.length === inputData.length && inputData.length > 0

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
                checked={value.includes(data.val)}
                disabled={disabled || data.isDisabled}
                inputId={id + data.val}
                value={data} // Pass the whole data object for onCategoryChange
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
          className={`${disabled ? 'cursor-not-allowed' : 'cursor-pointer'} ${isLabelReverse && 'flex-row-reverse'} flex items-center gap-2`}
          htmlFor={`${id}-select-all`}
        >
          <Checkbox
            checked={isAllSelected}
            disabled={disabled}
            inputId={`${id}-select-all`}
            name='selectAll'
            onChange={onSelectAllChange}
          />
          <span className={`${disabled ? 'text-gray-300' : 'text-gray-700'}`}>
            전체
          </span>
        </label>
      )}
      {/* 체크박스 데이터 */}
      {inputData.map(data => (
        <label
          className={`${disabled || data.isDisabled ? 'cursor-not-allowed' : 'cursor-pointer'} ${isLabelReverse && 'flex-row-reverse'} flex items-center gap-2`}
          htmlFor={id + data.val}
          key={data.val}
        >
          <Checkbox
            {...other}
            checked={value.includes(data.val)}
            disabled={disabled || data.isDisabled}
            inputId={id + data.val}
            value={data} // Pass the whole data object for onCategoryChange
            onChange={onCategoryChange}
          />
          <span
            className={`${disabled || data.isDisabled ? 'text-gray-300' : 'text-gray-700'}`}
          >
            {data.txt}
          </span>
        </label>
      ))}
    </div>
  )
}

export default FormCheckboxGroups
