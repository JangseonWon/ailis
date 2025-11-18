// ID - CUST_CHGE_CMPR_POP
import { ApiDataTable } from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function CustomerHistoryViewDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.CustomerHistoryViewDlg)

  const dtColumns: ColumnProps[] = [
    {
      header: '항목',
      field: 'columns01',
      style: { width: '120px' },
    },
    {
      header: '변경전',
      field: 'columns02',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '변경후',
      field: 'columns03',
      bodyStyle: { textAlign: 'right' },
    },
  ]

  const headerTemplate = '고객데이타변경비교팝업'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='닫기'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '600px' }}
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
          scrollHeight='330px'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
