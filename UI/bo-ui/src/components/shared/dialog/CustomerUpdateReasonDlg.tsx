import { Form, FormField, FormRow, FormTextarea } from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useState, useEffect } from 'react'

export default function CustomerUpdateReasonDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.CustomerUpdateReasonDlg)
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const [updateReason, setUpdateReason] = useState('')
  const [charLength, setCharLength] = useState(0)

  // dialogData에서 onConfirm 콜백 가져오기
  const onConfirm = (dialogData as any)?.onConfirm

  const MAX_CHARS = 1000 // varchar(1000) 최대 문자 수

  // 다이얼로그가 열릴 때 초기화
  useEffect(() => {
    if (isDialogShow) {
      setUpdateReason('')
      setCharLength(0)
    }
  }, [isDialogShow])

  // 입력값 변경 시 문자 수 계산
  const handleChange = (value: string) => {
    const chars = value.length

    // 문자 수 제한 초과 시 입력 차단
    if (chars > MAX_CHARS) {
      openAlert('알림', `입력 가능한 문자 수를 초과했습니다. (최대: ${MAX_CHARS}자, 현재: ${chars}자)`)
      return
    }

    setUpdateReason(value)
    setCharLength(chars)
  }

  const handleConfirm = () => {
    const trimmedReason = updateReason.trim()

    if (!trimmedReason) {
      openAlert('알림', '수정사유를 입력해주세요.')
      return
    }

    const chars = trimmedReason.length
    if (chars > MAX_CHARS) {
      openAlert('알림', `입력 가능한 문자 수를 초과했습니다. (최대: ${MAX_CHARS}자, 현재: ${chars}자)`)
      return
    }

    // 부모 컴포넌트로부터 전달받은 콜백 실행
    if (onConfirm) {
      onConfirm(trimmedReason)
    }
    closeDialog()
  }

  const headerTemplate = dialogData.header || '고객정보 수정사유 등록'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        outlined
        severity='danger'
        size='large'
        onClick={() => closeDialog()}
      />
      <Button label='저장' size='large' onClick={handleConfirm} />
    </div>
  )

  return (
    <Dialog
      blockScroll
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '50vw' }}
      visible={isDialogShow}
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='수정사유'>
              <FormTextarea
                rows={5}
                value={updateReason}
                onChange={e => handleChange(e.target.value)}
              />
              <div className='text-sm text-gray-600 mt-2'>
                사용량: {charLength} / {MAX_CHARS} 자
              </div>
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
