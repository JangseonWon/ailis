// ID - COMM_DEPT_REG
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function CustomDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.CustomDlg)

  const headerTemplate = dialogData.header

  const footerTemplate = dialogData.footer && (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      {dialogData.footer.close && (
        <Button
          label={dialogData.footer.close.txt || '닫기'}
          severity='danger'
          size='large'
          outlined
          onClick={() => closeDialog()}
        />
      )}
      {dialogData.footer.confirm && (
        <Button label={dialogData.footer.confirm.txt || '확인'} size='large' />
      )}
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ maxWidth: '500px' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <div className='whitespace-pre-line'>{dialogData.content}</div>
      </TwDlgBodyInner>
    </Dialog>
  )
}
