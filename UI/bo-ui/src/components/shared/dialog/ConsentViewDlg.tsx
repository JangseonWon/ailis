// ID - RECP_AGREE_VIEW
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'
import imgPage404 from '@assets/images/common/not-yet-support.png'

export default function ConsentViewDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.ConsentViewDlg)

  const headerTemplate = '의뢰서 동의서 보기'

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
        <div className='flex justify-center'>
          <img alt="Comm'On" className='w-auto' src={imgPage404} />
        </div>
      </TwDlgBodyInner>
    </Dialog>
  )
}
