// ID - COMM_MENU_REG
import { IconClose } from '@components/icons'
import {
  Form,
  FormDlgSearch,
  FormField,
  FormFileInput,
  FormInput,
  FormRow,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'


export default function MenuDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.MenuDetailDlg)

  const headerTemplate = <div>메뉴관리 등록</div>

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
      style={{ width: '50vw' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='메뉴번호'>
              <FormInput value='자동생성' disabled />
            </FormField>
            <FormField label='메뉴명'>
              <FormInput />
            </FormField>
            <FormField label='리소스'>
              <FormDlgSearch dialogType={DialogType.ResourcesSearchDlg} />
            </FormField>
            <FormField label='메뉴아이콘'>
              <FormFileInput />
            </FormField>
            <FormField label='사용권한'>
              <FormInput readOnly />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
