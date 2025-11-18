import { FormInput } from '@/components'
import { IconPaperClip, IconUpload } from '@components/shared/icons'
import { Button } from 'primereact/button'
import { InputText } from 'primereact/inputtext'
import React, { useRef } from 'react'

interface Props {
  value?: string
  onChange: (event: React.ChangeEvent<HTMLInputElement>) => void
  name?: string
  className?: string
  type?: 'default' | 'group'
}

function FormFileInput({
  value,
  onChange,
  name,
  className,
  type = 'default',
}: Props) {
  const fileRef = useRef<HTMLInputElement>(null)
  return (
    <div className='w-full'>
      <input className='hidden' ref={fileRef} type='file' />
      {type === 'default' ? (
        <div className='relative flex items-center gap-x-[8px]'>
          <input
            className='hidden'
            type='file'
            onChange={onChange}
            name={name}
          />
          <Button
            severity='info'
            type='button'
            outlined
            onClick={() => fileRef && fileRef.current?.click()}
          >
            <IconPaperClip size={14} />
            파일찾기
          </Button>
          <FormInput
            value={value || ''}
            placeholder='선택된 파일 없음'
            readOnly
          />
        </div>
      ) : (
        <div className={`flex ${className}`}>
          <Button
            className='!rounded-e-none'
            severity='info'
            type='button'
            outlined
            onClick={() => fileRef && fileRef.current?.click()}
          >
            파일 선택
          </Button>
          <InputText
            className='!rounded-none !border-x-0'
            placeholder='선택된 파일 없음'
            readOnly
          />
          <Button
            className='!rounded-s-none'
            severity='secondary'
            type='button'
          >
            <IconUpload size={14} />
            업로드
          </Button>
        </div>
      )}
    </div>
  )
}

export default FormFileInput
