// ID - COMM_SYSCODE_REG
import { IconClose } from '@components/icons'
import {
  Form,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'


export default function CodeDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.CodeDetailDlg)

  const headerTemplate = <div>시스템 코드 등록</div>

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
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='코드' required>
              <FormInput />
            </FormField>
            <FormField label='코드명' required>
              <FormInput />
            </FormField>
            <FormField label='코드약어명'>
              <FormInput />
            </FormField>
            <FormField label='코드 설명'>
              <FormInput />
            </FormField>
            <FormField label='영문코드약어명'>
              <FormInput />
            </FormField>
            <FormField label='상위코드'>
              <FormInput />
            </FormField>
            <FormField label='정렬순서' required>
              <FormInput />
            </FormField>
            <FormField label='사용여부' required>
              <FormSelect />
            </FormField>
            <FormField label='etc1'>
              <FormInput />
            </FormField>
            <FormField label='etc2'>
              <FormInput />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='etc3'>
              <FormInput />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
