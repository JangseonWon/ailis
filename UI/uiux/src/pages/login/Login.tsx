// ID - COMM_LOGIN
import { IconLock, IconUser } from '@components/icons'
import { Button } from 'primereact/button'
import { Checkbox } from 'primereact/checkbox'
import { InputText } from 'primereact/inputtext'
import React, { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import imgLogo from '@assets/images/common/logo_login.png'


function Page() {
  const navigate = useNavigate()
  const [checked, setChecked] = useState(false)

  return (
    <div className='flex h-screen items-center justify-center'>
      <div className='w-[480px] space-y-16 rounded-lg border border-gray-300 bg-white p-[60px] text-center'>
        <img alt='로고' className='inline-block' src={imgLogo} />
        <form className='space-y-8'>
          <div className='relative'>
            <InputText
              className='cn-login-input'
              placeholder='아이디를 입력해주세요 '
              size='large'
            />
            <IconUser
              className='absolute left-[8px] top-[14px] text-gray-600'
              size={20}
            />
          </div>
          <div className='relative'>
            <InputText
              className='cn-login-input'
              placeholder='비밀번호를 입력해주세요'
              size='large'
            />
            <IconLock className='absolute left-[8px] top-[14px] text-gray-600' />
          </div>
          <Button
            className='cn-login-button w-full justify-center !py-[16px] !text-md'
            color='primary'
            onClick={() => navigate(`/`)}
          >
            로그인
          </Button>
          <div className='flex'>
            <label className='cursor-pointer' htmlFor='check01'>
              <Checkbox
                checked={checked}
                inputId='check01'
                onChange={e => setChecked(!!e.checked)}
              />
              <span className='ml-2 text-gray-700'>아이디 기억</span>
            </label>
          </div>
        </form>
      </div>
    </div>
  )
}

export default Page
