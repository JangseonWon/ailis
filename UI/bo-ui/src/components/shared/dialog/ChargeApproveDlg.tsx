// ID - CUST_PRCE_APPR
import { Form, FormField, FormRow, FormTextarea } from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useEffect, useState } from 'react'

export default function ChargeApproveDlg() {
  const { isDialogShow, closeDialog, dialogData, actionTrigger } =
    useDialog(DialogType.ChargeApproveDlg)

  const [apprMemo, setApprMemo] = useState('')

  useEffect(() => {
    if (isDialogShow) {
      setApprMemo('')
    }
  }, [isDialogShow])

  const headerTemplate = '고객수가 승인처리'

  const handleApprove = () => {
    actionTrigger('onApprove', apprMemo)
  }

  const handleReject = () => {
    actionTrigger('onReject')
  }

  const handleClose = () => {
    setApprMemo('')
    closeDialog()
  }

  const footerTemplate = (
    <div className='flex w-full justify-center gap-2 border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='secondary'
        size='large'
        outlined
        onClick={handleClose}
      />
      <Button
        label='반려'
        severity='danger'
        size='large'
        onClick={handleReject}
      />
      <Button label='승인' severity='success' size='large' onClick={handleApprove} />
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
      onHide={handleClose}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='승인 메모'>
              <FormTextarea
                name='apprMemo'
                value={apprMemo}
                onChange={e => setApprMemo(e.target.value)}
                rows={5}
                placeholder='승인 메모를 입력하세요 (선택사항)'
              />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
