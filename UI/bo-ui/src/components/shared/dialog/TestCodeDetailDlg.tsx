// ID - CUST_TST_CD_MPG_REG
import {
  Form,
  FormAutoInput,
  FormField,
  FormInput,
  FormRow,
  PageSubTitle,
} from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function TestCodeDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.TestCodeDetailDlg)

  const headerTemplate = '고객검사코드 맵핑 등록'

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

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '600px' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <PageSubTitle>고객</PageSubTitle>
        <Form>
          <FormRow dlClass='grid grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='고객명'>
              <FormAutoInput />
            </FormField>
            <FormField label='검사코드'>
              <FormInput />
            </FormField>
            <FormField label='부속코드'>
              <FormInput />
            </FormField>
            <FormField label='검사항목명'>
              <FormInput />
            </FormField>
          </FormRow>
        </Form>
        <PageSubTitle>지놈</PageSubTitle>
        <Form>
          <FormRow dlClass='grid grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='검사코드'>
              <FormAutoInput />
            </FormField>
            <FormField label='검사항목명'>
              <FormInput />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
