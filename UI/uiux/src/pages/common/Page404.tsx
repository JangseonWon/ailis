import React from 'react'

import imgPage404 from '@assets/images/common/not-yet-support.png'
import { PageContent } from '@components/index'

function Page() {
  return (
    <PageContent>
      <div className='flex w-full items-center justify-center lg:min-h-[80vh]'>
        <img
          alt="Comm'On"
          className='inline-block md:w-auto'
          src={imgPage404}
        />
      </div>
    </PageContent>
  )
}
export default Page
