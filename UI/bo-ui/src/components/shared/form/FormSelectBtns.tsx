import { SelectButton, SelectButtonProps } from 'primereact/selectbutton'
import React from 'react'

function FormSelectBtns({ options, value, onChange }: SelectButtonProps) {
  return (
    <SelectButton
      options={options}
      value={value}
      onChange={onChange}
    />
  )
}

export default FormSelectBtns
