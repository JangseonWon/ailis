// ID - COMM_AUTH_RSRC_REG
import {
  Form,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
} from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function FeatureAuthDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.FeatureAuthDetailDlg)

  const headerTemplate = <div>기능별 권한설정 등록</div>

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
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='리소스ID'>
              <FormInput readOnly />
            </FormField>
            <FormField label='리소스명'>
              <FormInput />
            </FormField>
            <FormField label='유형'>
              <FormSelect />
            </FormField>
            <FormField label='경로(Path)'>
              <FormInput />
            </FormField>
            <FormField label='메서드'>
              <FormSelect />
            </FormField>
            <FormField label='사용권한'>
              <FormSelect />
            </FormField>
            <FormField label='계층(Depth)'>
              <FormSelect />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
