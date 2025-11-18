// ID - COMM_USER_POP
import userService from '@/core/services/system/user.service'
import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRow,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useUserSearchDlg } from '@hooks/system/user/useUserSearchDlg'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React from 'react'

export default function UserSearchDlg() {
  const { isDialogShow, closeDialog, actionTrigger } = useDialog(
    DialogType.UserSearchDlg
  )

  const {
    values,
    handleChange,
    submitForm,
    searchParam,
    handleReset,
    dtColumns,
    selectedUser,
    handleSelectionChange,
    handleApply,
  } = useUserSearchDlg({
    onApply: user => {
      actionTrigger('onSelect', user)
      closeDialog()
    },
  })

  const headerTemplate = '사용자조회'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        severity='danger'
        size='large'
        outlined
        onClick={() => closeDialog()}
      />
      <Button label='적용' size='large' onClick={handleApply} />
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
        handleReset()
      }}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='사용자 아이디'>
              <FormInput
                name='userId'
                value={values.userId}
                onChange={handleChange}
              />
            </FormField>
            <FormField label='사용자명'>
              <FormInput
                name='userNm'
                value={values.userNm}
                onChange={handleChange}
              />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns submitForm={submitForm} initialize={handleReset} />
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          api={userService.searchUsers}
          columns={dtColumns}
          dataKey='userId'
          emptyMessage={customEmptyMessage()}
          params={searchParam}
          selection={selectedUser}
          onSelectionChange={handleSelectionChange}
          scrollHeight='430px'
          selectionMode='single'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
