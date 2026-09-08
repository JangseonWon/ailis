import { DEFAULT_ITEM_SIZE, VIRTUAL_SCROLL_THRESHOLD } from './constants'
import {
  MultiSelect,
  MultiSelectChangeEvent,
  MultiSelectProps,
} from 'primereact/multiselect'

interface Props extends Omit<MultiSelectProps, 'onChange'> {
  onChange?: (e: MultiSelectChangeEvent) => void
  /** 가상 스크롤 행 높이(px). 기본값: 38 */
  itemHeight?: number
}

function FormMultiSelect({
  className = 'w-full',
  display = 'comma',
  options = [],
  onChange,
  value,
  optionLabel = 'label',
  optionValue = 'value',
  filter,
  itemHeight = DEFAULT_ITEM_SIZE,
  virtualScrollerOptions,
  ...other
}: Props) {
  const autoFilter = filter ?? options.length >= 4
  const autoVirtualScroller =
    virtualScrollerOptions === undefined && options.length >= VIRTUAL_SCROLL_THRESHOLD
      ? { itemSize: itemHeight }
      : virtualScrollerOptions

  return (
    <div className={`min-w-0 flex-1 ${className}`}>
      <MultiSelect
        {...other}
        display={display}
        emptyFilterMessage='검색 결과가 없습니다.'
        filter={autoFilter}
        optionLabel={optionLabel}
        optionValue={optionValue}
        options={options}
        value={value}
        virtualScrollerOptions={autoVirtualScroller}
        resetFilterOnHide
        onChange={onChange}
      />
    </div>
  )
}

export default FormMultiSelect
