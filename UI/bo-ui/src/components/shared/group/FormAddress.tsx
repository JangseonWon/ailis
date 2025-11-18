import { FormInput } from '@/components'
import { IconSearch } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { Button } from 'primereact/button'
import React from 'react'

interface FormAddressProps {
  zipCodeName: string
  addressName: string
  addressDetailName: string
  values: {
    [key: string]: string | undefined
  }
  onChange: (field: string, value: any) => void
  onBlur?: any
}

function FormAddress({
  zipCodeName,
  addressName,
  addressDetailName,
  values,
  onChange,
  onBlur,
}: FormAddressProps) {
  const PostSearchDlg = useDialog(DialogType.PostSearchDlg)

  return (
    <>
      <Button
        severity='info'
        type='button'
        outlined
        onClick={() =>
          PostSearchDlg.openDialog({
            actions: {
              onSelectAddress: (selectedAddress: {
                zipCode: string
                address: string
              }) => {
                onChange(zipCodeName, selectedAddress.zipCode)
                onChange(addressName, selectedAddress.address)
              },
            },
          })
        }
      >
        <IconSearch size={14} />
        우편번호찾기
      </Button>
      <FormInput
        className='max-w-[100px]'
        name={zipCodeName}
        value={values[zipCodeName] || ''}
        onChange={e => onChange(zipCodeName, e.target.value)}
        onBlur={onBlur}
        readOnly
      />
      <FormInput
        name={addressName}
        value={values[addressName] || ''}
        onChange={e => onChange(addressName, e.target.value)}
        onBlur={onBlur}
        readOnly
      />
      <FormInput
        name={addressDetailName}
        value={values[addressDetailName] || ''}
        onChange={e => onChange(addressDetailName, e.target.value)}
        onBlur={onBlur}
        placeholder='상세주소'
      />
    </>
  )
}

export default FormAddress
