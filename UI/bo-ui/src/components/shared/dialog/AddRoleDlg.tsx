import { ApiDataTable } from '@/components'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { useAddRoleDlg } from '@/hooks/system/user/useAddRoleDlg' // 경로 수정
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function AddRoleDlg() {
  const {
    isDialogShow,
    closeDialog,
    dtColumns,
    allRoles,
    selectedRoles,
    setSelectedRoles,
    handleSave,
  } = useAddRoleDlg()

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
      <Button label='저장' size='large' onClick={handleSave} />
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
      onHide={() => closeDialog()}
    >
      <TwDlgBodyInner>
        <ApiDataTable
          apiData={allRoles}
          columns={dtColumns}
          dataKey="cd"
          emptyMessage={customEmptyMessageThin()}
          scrollHeight='430px'
          selection={selectedRoles}
          onSelectionChange={e => setSelectedRoles(e.value)}
          isHideTotal
          scrollable
        />
      </TwDlgBodyInner>
    </Dialog>
  )
}
