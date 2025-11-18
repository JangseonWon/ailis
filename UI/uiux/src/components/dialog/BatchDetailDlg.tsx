// ID - COMM_BATCH_REG
import { IconClose } from '@components/icons'
import {
  Form,
  FormDlgSearch,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  FormTextarea,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useState } from 'react'


export default function BatchDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.BatchDetailDlg)

  const headerTemplate = '배치작업관리 등록'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button label='저장' size='large' />
    </div>
  )
  const [value, setValue] = useState('')

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='작업명' required>
              <FormInput />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='업무구분' required>
              <FormSelect />
            </FormField>
            <FormField label='사용여부' required>
              <FormSelect />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='작업설명'>
              <FormTextarea rows={4} />
            </FormField>
            <FormField label='Job 아이디' required>
              <FormInput />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='실행스케쥴'>
              <FormSelect />
            </FormField>
            <FormField label='담당자' required>
              <FormDlgSearch dialogType={DialogType.UserSearchDlg} disabled />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='중복실행여부'>
              <FormRadioGroups
                inputData={[
                  { val: '1', txt: '중복차단' },
                  { val: '2', txt: '중복허용' },
                ]}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
