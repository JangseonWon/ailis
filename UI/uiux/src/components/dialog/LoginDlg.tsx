import { FormField, FormInput } from '@/components'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import type { DlgProps } from '@/types/common.ts'
import { Checkbox } from 'primereact/checkbox'
import { useState } from 'react'

type LoginDlgProps = DlgProps & {
  setIsLogin: (value: boolean) => void
}

export default function LoginDlg({ visible, setVisible, setIsLogin }: LoginDlgProps) {
  // 아이디 저장
  const [checked, setChecked] = useState(false)

  return (
    <Dialog
      header='로그인'
      visible={visible}
      style={{ width: '500px' }}
      onHide={() => {
        if (!visible) return
        setVisible(false)
      }}
    >
      <div className='relative pt-[26px] before:absolute before:left-0 before:top-0 before:h-[2px] before:w-full before:bg-gradient-to-r before:from-[#248437] before:to-[#00609F]'>
        <div className='space-y-4'>
          <FormField label='아이디' type='col' className='gap-y-1'>
            <FormInput placeholder='아이디를 입력해 주세요' />
          </FormField>
          <FormField label='비밀번호' type='col' className='gap-y-1'>
            <FormInput placeholder='비밀번호를 입력해 주세요' type='password' />
          </FormField>
          <div>
            <label className='align-items-center flex cursor-pointer gap-2' htmlFor='check01'>
              <Checkbox
                inputId='check01'
                onChange={(e) => setChecked(e.checked ?? false)}
                checked={checked}
              />
              <span className='text-sm font-normal text-black'>아이디저장</span>
            </label>
          </div>
        </div>
        <Button
          className='mt-9 !h-[52px] w-full'
          onClick={() => {
            setIsLogin(true)
            setVisible(false)
          }}
        >
          <span className='text-lg'>로그인</span>
        </Button>
      </div>
    </Dialog>
  )
}
