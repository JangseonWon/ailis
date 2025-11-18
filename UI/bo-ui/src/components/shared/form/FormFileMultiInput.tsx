import { IconClose, IconFile, IconPaperClip } from '@components/shared/icons'
import { Button } from 'primereact/button'
import React, { useRef, useState } from 'react'

function FormFileMultiInput() {
  const [files, setFiles] = useState<File[]>([])
  const fileInputRef = useRef<HTMLInputElement>(null)

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const newFiles = Array.from(e.target.files as FileList)
    setFiles(prevFiles => [...prevFiles, ...newFiles])
  }

  const handleFileRemove = (index: number) => {
    setFiles(prevFiles => prevFiles.filter((_, i) => i !== index))
  }

  const handleButtonClick = () => {
    fileInputRef.current?.click()
  }

  return (
    <div className='w-full'>
      <input
        className='hidden'
        ref={fileInputRef}
        type='file'
        multiple
        onChange={handleFileChange}
      />
      <Button
        severity='info'
        type='button'
        outlined
        onClick={handleButtonClick}
      >
        <IconPaperClip size={14} />
        파일찾기
      </Button>
      {files.length > 0 && (
        <div className='mt-2 w-full space-y-[8px] border border-[#E9E9E9] p-[8px]'>
          {files.map((file, index) => (
            <div className='flex items-center gap-[8px]' key={index}>
              <IconFile size={16} />
              <p className='max-w-[calc(100%-48px)] truncate'>{file.name}</p>
              <button
                className=' h-[16px] w-[16px]'
                type='button'
                onClick={() => handleFileRemove(index)}
              >
                <IconClose className='' size={16} width={2} />
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

export default FormFileMultiInput
