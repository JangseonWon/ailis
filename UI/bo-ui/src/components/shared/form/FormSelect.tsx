import { DEFAULT_ITEM_SIZE, VIRTUAL_SCROLL_THRESHOLD } from './constants'
import {
  Dropdown,
  DropdownChangeEvent,
  DropdownProps,
} from 'primereact/dropdown'

interface Props extends Omit<DropdownProps, 'onChange'> {
  onChange?: (e: DropdownChangeEvent) => void
  defaultOption?: boolean
  itemTemplate?: (option: any) => React.ReactNode
  valueTemplate?: (option: any) => React.ReactNode
  filter?: boolean
}

function FormSelect({
  className = 'w-full',
  options = [],
  onChange,
  value,
  defaultOption = false,
  defaultValue,
  optionLabel = 'code',
  itemTemplate,
  filter,
  virtualScrollerOptions,
  ...other
}: Props) {
  const defaultOptions = defaultOption
    ? [{ value: defaultValue, label: '전체' }, ...options]
    : options
  const autoFilter = filter ?? defaultOptions.length >= 4
  const autoVirtualScroller =
    virtualScrollerOptions === undefined &&
    defaultOptions.length >= VIRTUAL_SCROLL_THRESHOLD
      ? { itemSize: DEFAULT_ITEM_SIZE }
      : virtualScrollerOptions
  return (
    <div className={`min-w-0 flex-1 ${className}`}>
      <Dropdown
        {...other}
        emptyFilterMessage='검색 결과가 없습니다.'
        filter={autoFilter}
        itemTemplate={itemTemplate}
        optionLabel={optionLabel}
        options={defaultOptions}
        resetFilterOnHide={true}
        value={value}
        virtualScrollerOptions={autoVirtualScroller}
        onChange={onChange}
      />
    </div>
  )
}

export default FormSelect
