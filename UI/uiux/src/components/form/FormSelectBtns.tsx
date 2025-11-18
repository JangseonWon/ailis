import { SelectButton, SelectButtonProps } from 'primereact/selectbutton'
import React, { useState } from 'react'

function FormSelectBtns({ options, defaultValue }: SelectButtonProps) {
  const [value, setValue] = useState(defaultValue)

  return (
    <SelectButton
      options={options}
      value={value}
      onChange={e => setValue(e.value)}
    />
  )
}

export default FormSelectBtns
