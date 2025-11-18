import React from 'react'

interface Props {
  txt?: string
  path: string
}

function LinkBtn({ txt, path }: Props) {
  const displayText = txt || path

  return (
    <a
      className='underline underline-offset-4'
      href={path}
      rel='noreferrer'
      target='_blank'
    >
      {displayText}
    </a>
  )
}

export default LinkBtn
