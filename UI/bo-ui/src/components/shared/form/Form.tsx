import React from 'react'

interface Props {
  children: React.ReactNode
}

function Form(props: Props) {
  const { children } = props

  return (
    <form method='post'>
      <div className='cn-box-form mx-auto w-full bg-white'>{children}</div>
    </form>
  )
}

export default Form
