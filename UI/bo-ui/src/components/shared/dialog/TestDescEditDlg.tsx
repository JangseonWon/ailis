import { FormTextarea } from '@/components'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useTestDescEditDlg } from '@hooks/tst/tstItem/basic/useTestDescEditDlg'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useEffect } from 'react'

export default function TestDescEditDlg() {
  const { isDialogShow, closeDialog, dialogData, actionTrigger } = useDialog(
    DialogType.TestDescEditDlg
  )

  const { tempValue, setTempValue, handleConfirm, resetValue } =
    useTestDescEditDlg({
      isDialogShow,
      onConfirm: (value: string) => {
        actionTrigger('onConfirm', value)
        closeDialog()
      },
    })

  const fieldType = dialogData.fieldType || 'korean' // 'korean' or 'english'
  const initialValue = dialogData.initialValue || ''

  useEffect(() => {
    if (isDialogShow) {
      setTempValue(initialValue)
    }
  }, [isDialogShow, initialValue])

  const headerTemplate = fieldType === 'korean' ? '설명(한글)' : '설명(영문)'
  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => {
          closeDialog()
          resetValue()
        }}
      />
      <Button label='확인' size='large' onClick={handleConfirm} />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '850px' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
        resetValue()
      }}
    >
      <TwDlgBodyInner>
        <FormTextarea
          name='testDescValue'
          value={tempValue}
          onChange={e => setTempValue(e.target.value)}
          rows={10}
        />
      </TwDlgBodyInner>
    </Dialog>
  )
}
