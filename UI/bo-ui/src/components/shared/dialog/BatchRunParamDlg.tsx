import { Form, FormField, FormInput, FormRow } from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useEffect, useState } from 'react'

const parseParams = (input: string): Record<string, string> => {
  if (!input.trim()) return {}
  return Object.fromEntries(
    input
      .split(',')
      .map(s => s.trim().split('='))
      .filter(pair => pair.length === 2 && pair[0].trim())
      .map(([k, v]) => [k.trim(), v.trim()])
  )
}

export default function BatchRunParamDlg() {
  const { isDialogShow, closeDialog, dialogData } = useDialog(
    DialogType.BatchRunParamDlg
  )

  const [paramInput, setParamInput] = useState('')

  const onConfirm = (dialogData as any)?.onConfirm
  const batchJobNm = (dialogData as any)?.batchJobNm ?? ''

  useEffect(() => {
    if (isDialogShow) {
      setParamInput('')
    }
  }, [isDialogShow])

  const handleConfirm = () => {
    const execParams = parseParams(paramInput)
    if (onConfirm) {
      onConfirm(execParams)
    }
    closeDialog()
  }

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        outlined
        severity='danger'
        size='large'
        onClick={() => closeDialog()}
      />
      <Button label='실행' size='large' onClick={handleConfirm} />
    </div>
  )

  return (
    <Dialog
      blockScroll
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={`배치 수동 실행 - ${batchJobNm}`}
      style={{ width: '40vw' }}
      visible={isDialogShow}
      onHide={() => closeDialog()}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid grid-cols-[25%_75%]' rowType='custom'>
            <FormField label='실행 파라미터'>
              <FormInput
                placeholder='startDt=20250901, endDt=20251231'
                value={paramInput}
                onChange={e => setParamInput(e.target.value)}
              />
              <div className='mt-1 text-sm text-gray-500'>
                콤마(,)로 구분하여 key=value 형식으로 입력 (선택)
              </div>
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
