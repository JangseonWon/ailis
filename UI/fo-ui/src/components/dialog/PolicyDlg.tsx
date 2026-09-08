import { DialogType } from '@/core/enums/common.enums'
import useDialog from '@/hooks/shared/useDialog'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { useTranslation } from 'react-i18next'

export default function PolicyDlg() {
  const { t } = useTranslation('component/CustomDlg')
  const { isDialogShow, closeDialog, dialogData } = useDialog(DialogType.PolicyDlg)

  const footerTemplate = (
    <div className='flex w-full justify-center py-4'>
      <Button
        label={t('close')}
        severity='success'
        outlined
        onClick={() => closeDialog()}
      />
    </div>
  )

  return (
    <Dialog
      draggable={false}
      footer={footerTemplate}
      header={dialogData.header as string | undefined}
      pt={{
        content: { className: 'rounded-b-none' },
      }}
      style={{ width: '800px' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => closeDialog()}
    >
      <div className='max-h-[70vh] overflow-y-auto p-4'>
        <div className='whitespace-pre-line text-sm leading-relaxed'>
          {dialogData.content as string}
        </div>
      </div>
    </Dialog>
  )
}
