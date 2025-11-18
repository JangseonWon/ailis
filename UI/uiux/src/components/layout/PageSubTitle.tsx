import React from 'react'

interface PageSubTitleProps {
  children: React.ReactNode
}

function PageSubTitle({ children }: PageSubTitleProps) {
  return (
    <h3 className='flex items-center gap-1 text-left text-lg leading-none text-primary'>
      {children}
    </h3>
  )
}

export default PageSubTitle
