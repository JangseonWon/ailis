import React from 'react'

interface Props {
  children: React.ReactNode
  onSubmit?: (e: React.FormEvent<HTMLFormElement>) => void
}

function Form(props: Props) {
  const { children, onSubmit } = props

  const handleSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault()
    if (onSubmit) {
      onSubmit(e)
    }
  }

  return (
    <form method='post' onSubmit={handleSubmit}>
      <div className='cn-box-form mx-auto w-full bg-white'>{children}</div>
    </form>
  )
}

export default Form
