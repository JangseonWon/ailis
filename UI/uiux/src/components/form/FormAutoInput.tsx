import { AutoComplete, AutoCompleteProps } from 'primereact/autocomplete'
import React, { useState } from 'react'

function FormAutoInput({ className, ...other }: AutoCompleteProps) {
  const [value, setValue] = useState<string>('')
  const [items, setItems] = useState<string[]>([])

  const search = (event: any) => {
    setItems([...Array(10).keys()].map(item => `${event.query}-${item}`))
  }

  return (
    <div className={`flex-1 ${className}`}>
      <AutoComplete
        {...other}
        completeMethod={search}
        suggestions={items}
        value={value}
        onChange={e => setValue(e.value)}
      />
    </div>
  )
}

export default FormAutoInput
