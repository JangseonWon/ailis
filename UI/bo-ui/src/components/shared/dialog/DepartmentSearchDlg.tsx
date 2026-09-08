// ID - COMM_DEPT_POP
import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRow,
  SearchFormBtns,
} from '@/components'
import departmentService from '@/core/services/system/department.service'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useDepartmentSearchDlg } from '@hooks/system/department/useDepartmentSearchDlg'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useRef } from 'react'

export default function DepartmentSearchDlg() {
  const inputRef = useRef<HTMLInputElement>(null)

  const { isDialogShow, closeDialog, actionTrigger } = useDialog(
    DialogType.DepartmentSearchDlg
  )

  const {
    values,
    handleChange,
    submitForm,
    searchParam,
    dtColumns,
    selectedDept,
    handleSelectionChange,
    handleApply,
    handleReset,
  } = useDepartmentSearchDlg({
    onApply: department => {
      actionTrigger('onSelect', department)
    },
  })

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

  const headerTemplate = '부서조회'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog(() => { handleReset(); handleSelectionChange({ value: null }) })}
      />
      <Button
        label='적용'
        size='large'
        onClick={() => {
          handleApply()
          closeDialog(() => { handleReset(); handleSelectionChange({ value: null }) })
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
      onHide={() => closeDialog(() => { handleReset(); handleSelectionChange({ value: null }) })}
      onShow={handleDialogShow}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='부서코드'>
              <FormInput
                ref={inputRef}
                name='deptCd'
                value={values.deptCd}
                onChange={handleChange}
                onKeyDown={handleKeyDown}
              />
            </FormField>
            <FormField label='부서명'>
              <FormInput
                name='deptNm'
                value={values.deptNm}
                onChange={handleChange}
                onKeyDown={handleKeyDown}
              />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns submitForm={submitForm} initialize={handleReset} />
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        <ApiDataTable
          api={departmentService.searchDepartments}
          columns={dtColumns}
          dataKey='deptCd'
          emptyMessage={customEmptyMessageThin()}
          params={searchParam}
          selection={selectedDept}
          onSelectionChange={handleSelectionChange}
          selectionMode='single'
          scrollable
          scrollHeight='430px'
        />
      </TwDlgBodyInner>
    </Dialog>
  )
}
