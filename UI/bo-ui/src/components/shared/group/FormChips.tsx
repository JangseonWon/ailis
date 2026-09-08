import { IconClose } from '@components/shared/icons'
import { Chip } from 'primereact/chip'
import React from 'react'

export type ChipsGrp = {
  txt: string
  id?: bigint | string
}

interface Props {
  chipsList: ChipsGrp[]
}

function FormChips({ chipsList }: Props) {
  return (
    <div className='flex flex-wrap gap-2'>
      {chipsList?.map((item, idx) => (
        <Chip
          key={idx}
          label={item.txt}
          removeIcon={
            <button type='button'>
              <IconClose size={16} />
            </button>
          }
          removable
        />
      ))}
    </div>
  )
}

export default FormChips
