// ID - COMM_USER_POP
import { customEmptyMessage } from '@components/datatable/customTemplate'
import { IconClose } from '@components/icons'
import {
  ApiDataTable,
  Form,
  FormField,
  FormRow,
  FormSelect,
  SearchFormBtns,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import React from 'react'


export default function UserSearchDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.UserSearchDlg)

  const dtColumns: ColumnProps[] = [
    {
      selectionMode: 'single',
      style: { width: '36px' },
    },
    {
      header: '사용자아이디',
      field: 'columns01',
      style: { width: '180px' },
    },
    {
      header: '사용자명',
      field: 'columns02',
    },
    {
      header: '부서명',
      field: 'columns03',
      style: { width: '150px' },
    },
    {
      header: '직급',
      field: 'columns04',
      style: { width: '150px' },
    },
    {
      header: '휴대폰번호',
      field: 'columns05',
      style: { width: '150px' },
    },
    {
      header: '사용여부',
      field: 'columns06',
      style: { width: '100px' },
    },
  ]

  const headerTemplate = '임직원조회'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button label='적용' size='large' />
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
            <FormField label='검색대상'>
              <FormSelect />
            </FormField>
            <FormField label='사용여부'>
              <FormSelect />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns />
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData}
          columns={dtColumns}
          emptyMessage={customEmptyMessage()}
          scrollHeight='430px'
          selectionMode='single'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
