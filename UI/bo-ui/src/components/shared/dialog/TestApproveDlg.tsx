// ID - RECP_FC_APPROVAL
import { Form, FormField, FormRow, FormTextarea } from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { useState, useEffect } from 'react'

export default function TestApproveDlg() {
  const { isDialogShow, closeDialog, actionTrigger } =
    useDialog(DialogType.TestApproveDlg)

  const [apprMemo, setApprMemo] = useState('')
  const [isLoading, setIsLoading] = useState(false)

  // 다이얼로그가 열릴 때마다 메모 초기화
  useEffect(() => {
    if (isDialogShow) {
      setApprMemo('')
      setIsLoading(false)
    }
  }, [isDialogShow])

  const handleApprove = async () => {
    setIsLoading(true)
    try {
      await actionTrigger('onApprove', apprMemo)
    } finally {
      setIsLoading(false)
    }
  }

  const headerTemplate = '시검/취소 신청 승인처리'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        disabled={isLoading}
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button
        disabled={isLoading}
        label='승인'
        loading={isLoading}
        size='large'
        onClick={handleApprove}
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
        <Form>
          <FormRow dlClass='gird grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='승인 메모'>
              <FormTextarea
                disabled={isLoading}
                rows={5}
                value={apprMemo}
                onChange={e => setApprMemo(e.target.value)}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
