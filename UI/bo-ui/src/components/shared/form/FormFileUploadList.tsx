import { IconDownload, IconFile } from '@components/shared/icons'
import { Button } from 'primereact/button'

interface FileItem {
  id: string
  name: string
}

interface Props {
  fileData?: FileItem[]
}

function FormFileUploadList({ fileData }: Props) {
  return (
    <div className='space-y-1'>
      {fileData &&
        fileData.map(item => (
          <div className='flex items-center gap-x-[8px]' key={item.id}>
            <IconFile size={16} />
            {item.name}
            <Button
              className='!p-[5px]'
              severity='danger'
              type='button'
              outlined
            >
              <IconDownload />
            </Button>
          </div>
        ))}
    </div>
  )
}

export default FormFileUploadList
