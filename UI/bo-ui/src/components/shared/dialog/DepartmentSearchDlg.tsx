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
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useDepartmentSearchDlg } from '@hooks/system/department/useDepartmentSearchDlg'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function DepartmentSearchDlg() {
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
    handleApply: onApply,
    handleInitializeSearch,
  } = useDepartmentSearchDlg({
    onApply: department => {
      actionTrigger('onSelect', department)
      closeDialog()
    },
  })

  const headerTemplate = '부서조회'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button label='적용' size='large' onClick={onApply} />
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
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='부서코드'>
              <FormInput
                name='deptCd'
                value={values.deptCd}
                onChange={handleChange}
              />
            </FormField>
            <FormField label='부서명'>
              <FormInput
                name='deptNm'
                value={values.deptNm}
                onChange={handleChange}
              />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns
          submitForm={submitForm}
          initialize={handleInitializeSearch}
        />
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        <ApiDataTable
          api={departmentService.searchDepartments}
          columns={dtColumns}
          dataKey='deptCd'
          emptyMessage={customEmptyMessage()}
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
