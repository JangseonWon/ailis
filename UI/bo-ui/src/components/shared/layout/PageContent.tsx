import React, { HTMLAttributes } from 'react'

interface Props extends HTMLAttributes<HTMLDivElement> {
  type?: string
  className?: string
  children: React.ReactNode
}

function PageContent({ type, children, className }: Props) {
  return (
    <div
      className={`content rounded-md border border-layout-brd bg-white pb-8 ${type === 'list' ? 'space-y-4' : 'space-y-8'} ${type === 'tabs' ? '' : 'pt-8'} ${className}`}
    >
      {children}
    </div>
  )
}

export default PageContent
