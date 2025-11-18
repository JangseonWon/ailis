import React from 'react'

interface Props {
  children: React.ReactNode
}

function ContentTitle({ children }: Props) {
  return (
    <h5 className="text-secondary">
      {children}
    </h5>
  )
}

export default ContentTitle
