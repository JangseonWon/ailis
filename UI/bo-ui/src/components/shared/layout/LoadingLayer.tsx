import { ProgressSpinner } from 'primereact/progressspinner'
import React from 'react'

function LoadingLayer() {
  return (
    <div className='fixed z-[999] flex h-screen w-screen items-center justify-center bg-black/20'>
      <ProgressSpinner strokeWidth='6' />
    </div>
  )
}

export default LoadingLayer
