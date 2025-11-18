import React from 'react'

interface Props {
  pageTitle: React.ReactNode
  hasUnderline?: boolean
  className?: string
}

/* 기존(bo-ui-service)의 TitleBox 컴포넌트 역할 */
function PageTitle({ pageTitle, hasUnderline, className }: Props) {
  return (
    <div
      className={`content-header flex items-baseline justify-between px-4 pt-2 ${hasUnderline ? 'mb-4 border-b' : ''} ${className}`}
    >
      <h1 className='flex items-center gap-1 pb-2 text-left text-[20px] font-bold text-[#000]'>
        {pageTitle}
      </h1>
    </div>
  )
}

export default PageTitle
