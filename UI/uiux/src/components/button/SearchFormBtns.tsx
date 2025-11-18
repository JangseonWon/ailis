import { Button } from 'primereact/button'
import React from 'react'

interface Props {
  initialize?: () => void
  submitForm?: () => Promise<any>
  size?: 'small' | 'large' | undefined
}

function SearchFormBtns({ initialize, submitForm, size = 'large' }: Props) {
  return (
    <div className='flex flex-wrap justify-center gap-4'>
      <Button severity='secondary' size={size} outlined onClick={initialize}>
        초기화
      </Button>
      <Button severity='secondary' size={size} onClick={submitForm}>
        조회
      </Button>
    </div>
  )
}

export default SearchFormBtns
