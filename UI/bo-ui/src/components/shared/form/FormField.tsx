import React from 'react'

interface Props {
  dtClass?: string
  ddClass?: string
  ddParentClass?: string
  label?: React.ReactNode
  required?: boolean
  children?: React.ReactNode
  disabled?: boolean
  error?: string | false | undefined | string[]
}

function FormField(props: Props) {
  const {
    dtClass,
    ddClass,
    required,
    label,
    disabled,
    children,
    error,
    ddParentClass,
  } = props

  return (
    <>
      <dt className={dtClass}>
        <label
          className={`flex h-full items-center font-bold ${
            required
              ? 'relative before:absolute before:bottom-0 before:left-[-8px] before:top-0 before:z-10 before:my-auto before:h-[4px] before:w-[4px] before:rounded-full before:bg-error-300 before:content-[""]'
              : 'undefined'
          } ${disabled && 'text-gray-400'}`}
        >
          {label}
        </label>
      </dt>
      <dd className={`flex min-w-0 flex-col justify-center ${ddParentClass}`}>
        <div className={`flex items-center gap-x-[8px] ${ddClass}`}>
          {children}
        </div>
        {error && (
          <span className='mt-[4px] text-xs text-error-200'>{error}</span>
        )}
      </dd>
    </>
  )
}

export default FormField
