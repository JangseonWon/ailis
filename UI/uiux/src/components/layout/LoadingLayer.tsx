import React from 'react'

function LoadingLayer() {
  return (
    <div className='fixed z-[999] flex h-screen w-screen items-center justify-center bg-black/20'>
      로딩
      {/* TODO - Spinner Prime 변경  */}
      {/* <Spinner aria-label='Page Loading' size='md' /> */}
    </div>
  )
}

export default LoadingLayer
