// ID - COMM_LOGIN
import { AdminLoginReqDto, AuthResult } from '@/core/dto/shared/auth.dto'
import authService from '@/core/services/shared/auth.service'
import { IconLock, IconUser } from '@components/shared/icons'
import NotiText from '@components/shared/noti/NotiText'
import { DialogType } from '@enums/shared/common.enums'
import useApi from '@hooks/shared/api/useApi'
import useDialog from '@hooks/shared/useDialog'
import { useAuthUserStore } from '@store/useAuthUserStore'
import { useMenuStore } from '@/store/useMenuStore'
import { getMessages } from '@utils/shared/common.utils'
import dayjs from 'dayjs'
import { useFormik } from 'formik'
import { Button } from 'primereact/button'
import { Checkbox } from 'primereact/checkbox'
import { InputText } from 'primereact/inputtext'
import * as yup from 'yup'
import React, { useState } from 'react'
import { useNavigate, useSearchParams } from 'react-router-dom'
import imgLogo from '@assets/images/common/logo_login.png'

const initialValues: AdminLoginReqDto = {
  adminId: '',
  passwd: '',
}

function Page() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  // CustomDlg는 App 레벨(라우터 밖)에 마운트되어 있어 로그인 화면에서도 표시된다
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const [checked, setChecked] = useState(false)
  const setAuthEmployee = useAuthUserStore(
    (state: { setAuthEmployee: any }) => state.setAuthEmployee
  )
  const loadMenu = useMenuStore(state => state.loadMenu)

  // const { callApi: fetchLogout } = useApi<void, void>({
  //   api: authService.logout,
  //   onComplete: () => {
  //     sessionStorage.removeItem(SESS_ITEM_NAME)
  //     setAuthEmployee()
  //   },
  // })

  const { callApi } = useApi<AdminLoginReqDto, AuthResult>({
    api: authService.login,
    onSuccess: async (data: AuthResult) => {
      // dispatch(login(data))
      if (data.isSuccLogin) {
        const expirationTime = dayjs().add(data.timeLeftToken ?? 0, 'second')
        sessionStorage.setItem('timeLeftToken', expirationTime.toJSON())

        // 로그인 성공 시 메뉴 미리 로드
        await loadMenu()
      } else {
        openAlert('오류', data.reason)
      }
      navigate(searchParams.get('returnUrl') ?? '/', { replace: true })
    },
    onError: async (err: any) => {
      console.log('err: ', err)
      console.log('err.cause: ', err.cause)
      console.log('err.message: ', err.message)
      console.log('err.response: ', err.response)
      openAlert('오류', getMessages(err))
    },
  })

  const validationSchema = yup.object().shape({
    adminId: yup.string().required('아이디를 입력해주세요'),
    // .min(6, '아이디는 6자 이상 입력해주세요'),
    passwd: yup.string().required('비밀번호를 입력해주세요'),
  })

  const { values, handleChange, submitForm, errors, setFieldError } =
    useFormik<AdminLoginReqDto>({
      initialValues,
      validationSchema,
      validateOnMount: false,
      validateOnChange: false,
      onSubmit: () => {
        callApi({ adminId: values.adminId, passwd: values.passwd })
      },
    })

  return (
    <div className='flex h-screen items-center justify-center'>
      <div className='w-[480px] space-y-16 rounded-lg border border-gray-300 bg-white p-[60px] text-center'>
        <img alt='로고' className='inline-block' src={imgLogo} />
        <form className='space-y-8' onKeyDown={e => {
          if (e.key === 'Enter') {
            e.preventDefault();
            submitForm();
          }
        }}>
          <div className='relative'>
            <InputText
              autoComplete='username'
              className='cn-login-input'
              id='adminId'
              name='adminId'
              placeholder='아이디를 입력해주세요 '
              size='large'
              value={values.adminId}
              onChange={handleChange}
            />
            <IconUser
              className='absolute left-[8px] top-[14px] text-gray-600'
              size={20}
            />
            {errors.adminId && (
              <NotiText className='mt-[4px]' type='error'>
                아이디를 입력해주세요
              </NotiText>
            )}
          </div>
          <div className='relative'>
            <InputText
              autoComplete='current-password'
              className='cn-login-input'
              id='passwd'
              name='passwd'
              placeholder='비밀번호를 입력해주세요'
              size='large'
              type='password'
              value={values.passwd}
              onChange={handleChange}
            />
            <IconLock className='absolute left-[8px] top-[14px] text-gray-600' />
            {errors.passwd && (
              <NotiText className='mt-[4px]' type='error'>
                비밀번호를 입력해주세요
              </NotiText>
            )}
          </div>
          <Button
            className='cn-login-button w-full justify-center !py-[16px] !text-md'
            color='primary'
            type='button'
            onClick={submitForm}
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
