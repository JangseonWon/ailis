// ID - CUST_CHGE_CMPR_POP
import {ApiDataTableSWR} from '@/components'
import {IconClose} from '@components/shared/icons'
import {customEmptyMessageThin} from '@components/shared/datatable/customTemplate'
import {DialogType} from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import {TwDlgBodyInner} from '@utils/tw-list-guide'
import {Button} from 'primereact/button'
import {Dialog} from 'primereact/dialog'
import React from 'react'
import {useCustomerHistoryViewDlg} from '@hooks/customer/useCustomerHistoryViewDlg'
import {CustomerHistoryResponse} from '@/core/dto/customer/customerHistory.dto'

export default function CustomerHistoryViewDlg() {
  const { isDialogShow, closeDialog, dialogData } =
    useDialog(DialogType.CustomerHistoryViewDlg)

  const logId = (dialogData as CustomerHistoryResponse)?.custMstHstId || ''
  const updateReason = (dialogData as CustomerHistoryResponse)?.updateReason || ''

  const { historyViewColumns, fetchDetailHistory } = useCustomerHistoryViewDlg({ updateReason })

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
        <ApiDataTableSWR
          api={fetchDetailHistory}
          params={{ logId }}
          columns={historyViewColumns}
          emptyMessage={customEmptyMessageThin()}
          scrollHeight='330px'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
