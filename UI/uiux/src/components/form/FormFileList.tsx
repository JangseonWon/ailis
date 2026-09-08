import { Button } from 'primereact/button'
import { Fragment } from 'react'

interface FileItem {
  name: string
  key: string
}

interface FormFileListProps {
  fileItems: FileItem[]
}

export default function FormFileList({ fileItems }: FormFileListProps) {
  return (
    <div className='flex flex-wrap items-center gap-x-6 gap-y-2 border border-gray-110 p-5'>
      {fileItems.map((item, index) => (
        <Fragment key={item.key}>
          <div className='flex items-center gap-2'>
            <p className='font-normal text-gray-50'>{item.name}</p>
            <Button icon='pi pi-download' severity='danger' size='small' />
          </div>
          {fileItems.length !== index + 1 && <span className='font-normal text-gray-90'>/</span>}
        </Fragment>
      ))}
    </div>
  )
}
