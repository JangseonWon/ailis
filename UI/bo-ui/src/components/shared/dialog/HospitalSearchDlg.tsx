import { ApiDataTable } from '@/components'
import hospitalService from '@/core/services/customer/hospital.service'
import {
  Form,
  FormField,
  FormInput,
  FormRow,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useHospitalSearchDlg } from '@hooks/system/hospital/useHospitalSearchDlg'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useRef } from 'react'

export default function HospitalSearchDlg() {
  const inputRef = useRef<HTMLInputElement>(null)

  const {
    values,
    handleChange,
    submitForm,
    handleReset,
    searchParam,
    selectedHospital,
    handleSelectionChange,
    handleApply,
    hospitalColumn,
  } = useHospitalSearchDlg({
    onApply: hospital => {
      actionTrigger('onSelect', hospital)
    },
  })

  const { isDialogShow, closeDialog, actionTrigger } = useDialog(
    DialogType.HospitalSearchDlg
  )

  const handleDialogShow = () => {
    inputRef.current?.focus()
  }

  const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Enter') {
      e.preventDefault()
      e.stopPropagation()
      submitForm()
    }
  }

  const headerTemplate = '심평원 병원 검색'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() =>
          closeDialog(() => {
            handleReset()
            handleSelectionChange({ value: null })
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
            handleSelectionChange({ value: null })
          })
        }}
      />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '50vw' }}
      visible={isDialogShow}
      blockScroll
      onHide={() =>
        closeDialog(() => {
          handleReset()
          handleSelectionChange({ value: null })
        })
      }
      onShow={handleDialogShow}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='병원명'>
              <FormInput
                ref={inputRef}
                name='careInstNm'
                value={values.careInstNm ?? ''}
                onChange={handleChange}
                onKeyDown={handleKeyDown}
              />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns initialize={handleReset} submitForm={submitForm} />
      </TwDlgBodyInner>

      <TwDivLine />

      <TwDlgBodyInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          api={hospitalService.getHospitalList}
          columns={hospitalColumn}
          dataKey='careInstId'
          params={searchParam}
          selection={selectedHospital}
          onSelectionChange={handleSelectionChange}
          emptyMessage={customEmptyMessageThin()}
          selectionMode='single'
          isPaginator
          scrollable
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
