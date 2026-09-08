import { ApiDataTable } from '@/components'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'
import { useTestItemSpecimenHistoryDlg } from '@hooks/tst/tstItem/tstSpecimen/useTestItemSpecimenHistoryDlg'
import { TestItemSpecimenLogsSearchParam } from '@/core/dto/tst/tstItem.dto'

export default function TestItemSpecimenHistoryDlg() {
  const { isDialogShow, closeDialog, dialogData } = useDialog(DialogType.TestItemSpecimenHistoryDlg)
  const { historyColumns, fetchHistory } = useTestItemSpecimenHistoryDlg()

  const headerTemplate = dialogData.header || '검체 변경이력'
  const searchParams = { tstCd: dialogData.tstCd, spcmCd: dialogData.spcmCd } as TestItemSpecimenLogsSearchParam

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
      style={{ width: '1200px' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          api={fetchHistory}
          params={searchParams}
          columns={historyColumns}
          emptyMessage={customEmptyMessageThin()}
          scrollHeight='400px'
          isHideTotal
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}