import { DialogType } from '@/core/enums/common.enums'
import useDialog from '@/hooks/shared/useDialog'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { useTranslation } from 'react-i18next'

export default function CustomDlg() {
  const { t } = useTranslation('component/CustomDlg')
  const { isDialogShow, closeDialog, dialogData } = useDialog(DialogType.CustomDlg)

  const headerTemplate = dialogData.header as string | undefined

  const footer = dialogData.footer as {
    close?: { txt?: string; onClose?: () => void }
    confirm?: { txt?: string }
  } | undefined

  const footerTemplate = footer && (
    <div className='flex w-full justify-center py-4'>
      {footer.close && (
        <Button
          label={footer.close.txt || t('close')}
          severity='success'
          outlined
          onClick={() => { closeDialog(); footer.close?.onClose?.() }}
        />
      )}
      {footer.confirm && (
        <Button label={footer.confirm.txt || t('confirm')} size='large' />
      )}
    </div>
  )

  return (
    <Dialog
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      pt={{
        content: { className: 'rounded-b-none' },
      }}
      style={{ width: '500px' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => { closeDialog(); footer?.close?.onClose?.() }}
    >
      <div className='p-4'>
        <div className='whitespace-pre-line'>{dialogData.content as string}</div>
      </div>
    </Dialog>
  )
}
