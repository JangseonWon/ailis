import { IconSearch } from '@components/icons'
import { FormInput } from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { Button } from 'primereact/button'
import React from 'react'

function FormAddress() {
  const PostSearchDlg = useDialog(DialogType.PostSearchDlg)

  return (
    <>
      <Button
        severity='info'
        type='button'
        outlined
        onClick={() => PostSearchDlg.openDialog()}
      >
        <IconSearch size={14} />
        우편번호찾기
      </Button>
      <FormInput className='max-w-[100px]' value='12345' readOnly />
      <FormInput value='서울특별시 마포구 만리재로 47' readOnly />
      <FormInput placeholder='상세주소' />
    </>
  )
}

export default FormAddress
