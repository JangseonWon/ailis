import { FormDate, FormSelectBtns } from '@components/index'
import React from 'react'

function FormTerm() {
  return (
    <>
      <FormSelectBtns defaultValue='1주일' options={['1주일', '2주일']} />
      <FormDate />
      ~
      <FormDate />
    </>
  )
}

export default FormTerm
