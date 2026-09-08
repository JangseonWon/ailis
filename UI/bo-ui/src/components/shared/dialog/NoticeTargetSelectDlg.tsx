import { ApiDataTable } from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useNoticeTargetSelectDlg } from '@hooks/system/notice/useNoticeTargetSelectDlg'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function NoticeTargetSelectDlg() {
  const { isDialogShow, closeDialog, dialogData, actionTrigger } = useDialog(
    DialogType.NoticeTargetSelectDlg
  )

  const { nttgCodes, selectedTargets, handleSelectionChange, handleApply, dtColumns } =
    useNoticeTargetSelectDlg({
      onApply: (codes: string[]) => {
        actionTrigger('onApply', codes)
        closeDialog()
      },
      initialSelection: dialogData?.selectedCodes || [],
      isDialogShow,
    })

  const headerTemplate = '공지대상 선택'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        outlined
        severity='danger'
        size='large'
        onClick={() => closeDialog()}
      />
      <Button label='적용' size='large' onClick={handleApply} />
    </div>
  )

  return (
    <Dialog
      blockScroll
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '40vw' }}
      visible={isDialogShow}
      onHide={() => closeDialog()}
    >
      <TwDlgBodyInner>
        <ApiDataTable
          allowApiCall={false}
          apiData={nttgCodes}
          columns={dtColumns}
          dataKey='cd'
          emptyMessage={customEmptyMessageThin()}
          scrollHeight='300px'
          selection={selectedTargets}
          selectionMode='checkbox'
          onSelectionChange={handleSelectionChange}
          isHideTotal
          scrollable
        />
      </TwDlgBodyInner>
    </Dialog>
  )
}
