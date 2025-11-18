// ID - COMM_ADD_ROLE
import { customEmptyMessage } from '@components/datatable/customTemplate'
import { IconClose } from '@components/icons'
import { ApiDataTable } from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import React from 'react'


export default function AddRoleDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.AddRoleDlg)

  const dtColumns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '추가역할명',
      field: 'columns01',
      bodyStyle: { textAlign: 'left' },
    },
  ]

  const headerTemplate = '추가역할 설정'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button label='저장' size='large' />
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
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData}
          columns={dtColumns}
          emptyMessage={customEmptyMessage()}
          scrollHeight='430px'
          selectionMode='multiple'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
