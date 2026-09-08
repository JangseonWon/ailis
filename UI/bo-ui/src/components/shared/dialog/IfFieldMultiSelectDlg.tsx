import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRow,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useIfFieldMultiSelectDlg } from '@hooks/customer/useIfFieldMultiSelectDlg'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useRef } from 'react'

export default function IfFieldMultiSelectDlg() {
  const inputRef = useRef<HTMLInputElement>(null)

  const { isDialogShow, closeDialog, dialogData, actionTrigger } = useDialog(
    DialogType.IfFieldMultiSelectDlg
  )

  const {
    values,
    handleChange,
    handleReset,
    filteredFieldList,
    selectedFields,
    handleSelectionChange,
    handleApply,
    dtColumns,
  } = useIfFieldMultiSelectDlg({
    excludedFieldIds: dialogData?.excludedFieldIds || [],
    onApply: fields => {
      actionTrigger('onSelect', fields)
    },
    isDialogShow,
  })

  const handleDialogShow = () => {
    inputRef.current?.focus()
  }

  const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Enter') {
      e.preventDefault()
      e.stopPropagation()
    }
  }

  const headerTemplate = '필드 선택'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        outlined
        severity='danger'
        size='large'
        onClick={() =>
          closeDialog(() => {
            handleReset()
            handleSelectionChange({ value: [] })
          })
        }
      />
      <Button
        label='적용'
        size='large'
        onClick={() => {
          handleApply()
          closeDialog(() => {
            handleReset()
            handleSelectionChange({ value: [] })
          })
        }}
      />
    </div>
  )

  return (
    <Dialog
      blockScroll
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '50vw' }}
      visible={isDialogShow}
      onHide={() =>
        closeDialog(() => {
          handleReset()
          handleSelectionChange({ value: [] })
        })
      }
      onShow={handleDialogShow}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='필드 ID'>
              <FormInput
                ref={inputRef}
                name='ifFieldInfoId'
                value={values.ifFieldInfoId}
                onChange={handleChange}
                onKeyDown={handleKeyDown}
              />
            </FormField>
            <FormField label='필드명'>
              <FormInput
                name='ifFieldNm'
                value={values.ifFieldNm}
                onChange={handleChange}
                onKeyDown={handleKeyDown}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        <ApiDataTable
          apiData={filteredFieldList}
          columns={dtColumns}
          dataKey='ifFieldInfoId'
          emptyMessage={customEmptyMessageThin()}
          scrollHeight='430px'
          selection={selectedFields}
          selectionMode='checkbox'
          onSelectionChange={handleSelectionChange}
          isHideTotal
          scrollable
        />
      </TwDlgBodyInner>
    </Dialog>
  )
}
