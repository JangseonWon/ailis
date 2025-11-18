import React from 'react'

interface FormTextProps {
  children?: React.ReactNode
  className?: string
}

function FormText({ children, className }: FormTextProps) {
  return (
    <div
      className={`flex h-full flex-wrap items-center gap-x-[8px] gap-y-[4px] whitespace-pre-wrap py-1.5 font-bold ${className}`}
    >
      {children}
    </div>
  )
}

export default FormText
