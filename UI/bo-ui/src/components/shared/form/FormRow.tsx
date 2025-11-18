import React from 'react'

interface Props {
  rowType?:
    | 'full'
    | 'full-div'
    | 'half'
    | 'trisect'
    | 'verti'
    | 'flex'
    | 'quarter'
    | 'custom'
  dlClass?: string
  children: React.ReactNode
}

function FormRow(props: Props) {
  const { rowType = 'full', dlClass, children } = props

  return (
    <dl
      className={`cn-grid-${rowType} ${rowType === 'custom' && 'grid'} ${dlClass}`}
    >
      {children}
    </dl>
  )
}

export default FormRow
