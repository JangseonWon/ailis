import { IconSearch } from '@components/icons'
import { FormInput } from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import React from 'react'

type FormInputProps = React.ComponentProps<typeof FormInput>

interface Props extends FormInputProps {
  dialogType: DialogType
}

function FormDlgSearch({ dialogType, ...other }: Props) {
  const dialog = useDialog(dialogType)

  return (
    <>
      <FormInput {...other} />
      <button type='button' onClick={() => dialog.openDialog()}>
        <IconSearch />
      </button>
    </>
  )
}

export default FormDlgSearch
