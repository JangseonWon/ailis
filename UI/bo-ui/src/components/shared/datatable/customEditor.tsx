import { SelectOpt } from '@/core/dto/shared/shared.dto'
import { FormInput, FormSelect } from '@components/index'
import { Checkbox } from 'primereact/checkbox'
import { ColumnEditorOptions } from 'primereact/column'

export function CommonInputEditor({
  value,
  editorCallback,
}: ColumnEditorOptions) {
  return (
    <div className='px-4'>
      <FormInput
        value={value || ''}
        onChange={(e: React.ChangeEvent<HTMLInputElement>) => {
          editorCallback?.(e.target.value)
        }}
      />
    </div>
  )
}

export function CommonSelectEditor(
  { value, editorCallback }: ColumnEditorOptions,
  { options }: { options: SelectOpt[] }
) {
  return (
    <div className='px-4'>
      <FormSelect
        options={options}
        value={value}
        optionLabel='txt'
        optionValue='val'
        onChange={(e: any) => editorCallback?.(e.value)}
      />
    </div>
  )
}

export function CommonCheckboxEditor({
  value,
  editorCallback,
}: ColumnEditorOptions) {
  return (
    <div className='px-4' onClick={e => e.stopPropagation()}>
      <Checkbox
        checked={value === true}
        onChange={e => {
          editorCallback?.(e.checked ?? false)
        }}
      />
    </div>
  )
}
