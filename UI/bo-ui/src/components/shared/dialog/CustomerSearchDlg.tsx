// ID - COMM_CUST_POP
import { FormSelect } from '@/components'
import {
  ApiDataTable,
  Form,
  FormField,
  FormRow,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function CustomerSearchDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.CustomerSearchDlg)

  const dtColumns: ColumnProps[] = [
    {
      selectionMode: 'single',
      style: { width: '36px' },
    },
    {
      header: '고객코드',
      field: 'columns01',
      style: { width: '180px' },
    },
    {
      header: '고객명',
      field: 'columns02',
    },
    {
      header: '고객유형',
      field: 'columns03',
      style: { width: '200px' },
    },
    {
      header: '고객상태',
      field: 'columns04',
      style: { width: '200px' },
    },
    {
      header: '사용여부',
      field: 'columns05',
      style: { width: '100px' },
    },
  ]

  const headerTemplate = '고객조회'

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
