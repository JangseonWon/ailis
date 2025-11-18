// ID - COMM_DEPT_REG
import { IconClose } from '@components/icons'
import {
  Form,
  FormAddress,
  FormDate,
  FormDlgSearch,
  FormField,
  FormInput,
  FormPhoneNum,
  FormRow,
  FormSelect,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'


export default function DepartmentDetailDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.DepartmentDetailDlg)

  const headerTemplate = <div>부서 등록</div>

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
            <FormField label='부서코드' required>
              <FormInput />
            </FormField>
            <FormField label='부서명' required>
              <FormInput />
            </FormField>
            <FormField label='상위부서' required>
              <FormDlgSearch
                dialogType={DialogType.DepartmentSearchDlg}
                disabled
              />
            </FormField>
            <FormField label='부서장'>
              <FormDlgSearch dialogType={DialogType.UserSearchDlg} disabled />
            </FormField>
            <FormField label='부서레벨' required>
              <FormInput />
            </FormField>
            <FormField label='정렬순서' required>
              <FormInput />
            </FormField>
            <FormField label='부서유형' required>
              <FormSelect />
            </FormField>
            <FormField label='부서약어명'>
              <FormInput />
            </FormField>
            <FormField label='부서영문명'>
              <FormInput />
            </FormField>
            <FormField label='부서영문약어명'>
              <FormInput />
            </FormField>
            <FormField label='부서개설일' required>
              <FormDate />
            </FormField>
            <FormField label='부서폐쇄일'>
              <FormDate />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='사용여부' required>
              <FormSelect />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField label='전화번호' required>
              <FormPhoneNum />
            </FormField>
            <FormField label='팩스번호'>
              <FormPhoneNum />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='주소'>
              <FormAddress />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
