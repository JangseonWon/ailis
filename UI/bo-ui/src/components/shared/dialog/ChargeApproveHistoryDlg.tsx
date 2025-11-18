// ID - CUST_PRCE_APPR_HIST
import { ApiDataTable } from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function ChargeApproveHistoryDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.ChargeApproveHistoryDlg)

  const dtColumns: ColumnProps[] = [
    {
      header: '순번',
      field: 'columns01',
      style: { width: '80px' },
    },
    {
      header: '승인자',
      field: 'columns02',
      style: { width: '100px' },
    },
    {
      header: '부서',
      field: 'columns03',
      style: { width: '130px' },
    },
    {
      header: '직급',
      field: 'columns04',
      style: { width: '100px' },
    },
    {
      header: '승인상태',
      field: 'columns05',
      style: { width: '130px' },
    },
    {
      header: '승인완료일시',
      field: 'columns06',
      style: { width: '150px' },
    },
    {
      header: '승인메모',
      field: 'columns07',
      bodyStyle: { textAlign: 'left' },
    },
  ]

  const headerTemplate = '승인이력'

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
          scrollHeight='600px'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
