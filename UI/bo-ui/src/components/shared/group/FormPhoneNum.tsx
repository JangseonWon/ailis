import React, { useEffect, useState } from 'react'
import { FormInput } from '@/components'

interface Props {
  name: string
  value?: string
  onChange: (e: React.ChangeEvent<any>) => void
  onBlur?: (e: React.FocusEvent<any>) => void
}

function FormPhoneNum({ name, value = '', onChange, onBlur }: Props) {
  const [part1, setPart1] = useState('')
  const [part2, setPart2] = useState('')
  const [part3, setPart3] = useState('')

  useEffect(() => {
    const parts = value.split('-')
    setPart1(parts[0] || '')
    setPart2(parts[1] || '')
    setPart3(parts[2] || '')
  }, [value])

  const handlePartChange = (
    part: 'part1' | 'part2' | 'part3',
    partValue: string
  ) => {
    let newPart1 = part1,
      newPart2 = part2,
      newPart3 = part3

    if (part === 'part1') {
      newPart1 = partValue
      setPart1(partValue)
    } else if (part === 'part2') {
      newPart2 = partValue
      setPart2(partValue)
    } else {
      newPart3 = partValue
      setPart3(partValue)
    }

    // Construct the new value immediately after a part changes
    const newValue = `${newPart1}-${newPart2}-${newPart3}`
    const event = {
      target: {
        name: name,
        value: newValue,
      },
    } as React.ChangeEvent<any>
    onChange(event)
  }

  return (
    <>
      <FormInput
        value={part1}
        onChange={e => handlePartChange('part1', e.target.value)}
        onBlur={onBlur}
        maxLength={4}
      />
      -
      <FormInput
        value={part2}
        onChange={e => handlePartChange('part2', e.target.value)}
        onBlur={onBlur}
        maxLength={4}
      />
      -
      <FormInput
        value={part3}
        onChange={e => handlePartChange('part3', e.target.value)}
        onBlur={onBlur}
        maxLength={4}
      />
    </>
  )
}

export default FormPhoneNum
