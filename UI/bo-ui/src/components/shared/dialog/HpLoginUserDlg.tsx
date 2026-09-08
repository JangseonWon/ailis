import { Form, FormField, FormInput, FormRow, FormSelect } from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { InputMask } from 'primereact/inputmask'
import React, { useEffect, useState } from 'react'

interface FormState {
  loginId: string
  loginPswd: string
  loginPswdConfirm: string
  hpCustDiv: string
  loginNm: string
  loginPersonContact: string
  useYn: boolean
}

const initialFormState: FormState = {
  loginId: '',
  loginPswd: '',
  loginPswdConfirm: '',
  hpCustDiv: '',
  loginNm: '',
  loginPersonContact: '',
  useYn: true,
}

export default function HpLoginUserDlg() {
  const { isDialogShow, closeDialog, dialogData, actionTrigger } = useDialog(
    DialogType.HpLoginUserDlg
  )

  const mode: 'add' | 'edit' = (dialogData as any)?.mode ?? 'add'
  const rowData = (dialogData as any)?.rowData

  const [form, setForm] = useState<FormState>(initialFormState)
  const [errors, setErrors] = useState<Partial<Record<keyof FormState, string>>>({})
  const [pswdConfirmError, setPswdConfirmError] = useState<string>('')
  const [contactError, setContactError] = useState<string>('')

  const hpCustDivOptions: Array<{ label: string; value: string }> =
    (dialogData as any)?.hpCustDivOptions ?? []

  useEffect(() => {
    if (isDialogShow) {
      if (mode === 'edit' && rowData) {
        setForm({
          loginId: rowData.loginId ?? '',
          loginPswd: '',
          loginPswdConfirm: '',
          hpCustDiv: rowData.hpCustDiv ?? '',
          loginNm: rowData.loginNm ?? '',
          loginPersonContact: rowData.loginPersonContact ?? '',
          useYn: rowData.useYn ?? true,
        })
      } else {
        setForm(initialFormState)
      }
      setErrors({})
      setPswdConfirmError('')
      setContactError('')
    }
  }, [isDialogShow, mode, rowData])

  const validate = (): boolean => {
    const newErrors: Partial<Record<keyof FormState, string>> = {}
    let confirmError = ''
    let contactErr = ''

    if (!form.loginId.trim()) {
      newErrors.loginId = '로그인ID를 입력해주세요.'
    }

    if (mode === 'add') {
      if (!form.loginPswd.trim()) {
        newErrors.loginPswd = '비밀번호를 입력해주세요.'
      }
      if (!form.loginPswdConfirm.trim()) {
        confirmError = '비밀번호 확인을 입력해주세요.'
      } else if (form.loginPswd !== form.loginPswdConfirm) {
        confirmError = '비밀번호가 일치하지 않습니다.'
      }
    } else {
      // 수정 모드: 비밀번호 입력 시에만 일치 여부 검증
      if (form.loginPswd && form.loginPswd !== form.loginPswdConfirm) {
        confirmError = '비밀번호가 일치하지 않습니다.'
      }
    }

    // 휴대폰번호 형식 검증
    const phoneRegex = /^\d{3}-\d{4}-\d{4}$/
    if (form.loginPersonContact && !phoneRegex.test(form.loginPersonContact)) {
      contactErr = '휴대폰번호 형식이 올바르지 않습니다. (xxx-xxxx-xxxx)'
    }

    setErrors(newErrors)
    setPswdConfirmError(confirmError)
    setContactError(contactErr)
    return Object.keys(newErrors).length === 0 && confirmError === '' && contactErr === ''
  }

  const handleConfirm = () => {
    if (!validate()) return
    if (mode === 'edit') {
      actionTrigger('onUpdate', {
        loginId: form.loginId.trim(),
        ...(form.loginPswd.trim() ? { loginPswd: form.loginPswd.trim() } : {}),
        hpCustDiv: form.hpCustDiv || undefined,
        loginNm: form.loginNm.trim() || undefined,
        loginPersonContact: form.loginPersonContact || undefined,
        useYn: form.useYn,
      })
    } else {
      actionTrigger('onAdd', {
        loginId: form.loginId.trim(),
        loginPswd: form.loginPswd.trim(),
        hpCustDiv: form.hpCustDiv || undefined,
        loginNm: form.loginNm.trim() || undefined,
        loginPersonContact: form.loginPersonContact || undefined,
        useYn: form.useYn,
      })
    }
    closeDialog()
  }

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        outlined
        severity='danger'
        size='large'
        onClick={() => closeDialog()}
      />
      <Button label='저장' size='large' onClick={handleConfirm} />
    </div>
  )

  return (
    <Dialog
      blockScroll
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={
        mode === 'edit'
          ? '홈페이지 로그인 사용자 수정'
          : '홈페이지 로그인 사용자 추가'
      }
      style={{ width: '500px' }}
      visible={isDialogShow}
      onHide={() => closeDialog()}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow rowType='custom' dlClass='grid-cols-[120px_1fr]'>
            <FormField label='로그인ID' required>
              <FormInput
                disabled={mode === 'edit'}
                placeholder='로그인ID'
                value={form.loginId}
                onChange={e => setForm(prev => ({ ...prev, loginId: e.target.value }))}
              />
              {errors.loginId && (
                <p className='mt-1 text-sm text-red-500'>{errors.loginId}</p>
              )}
            </FormField>
          </FormRow>
          <FormRow rowType='custom' dlClass='grid-cols-[120px_1fr]'>
            <FormField label='비밀번호' required={mode === 'add'}>
              <FormInput
                placeholder={mode === 'edit' ? '변경 시 입력' : '비밀번호'}
                type='password'
                value={form.loginPswd}
                onChange={e => setForm(prev => ({ ...prev, loginPswd: e.target.value }))}
              />
              {errors.loginPswd && (
                <p className='mt-1 text-sm text-red-500'>{errors.loginPswd}</p>
              )}
            </FormField>
          </FormRow>
          <FormRow rowType='custom' dlClass='grid-cols-[120px_1fr]'>
            <FormField label='비밀번호 확인' required={mode === 'add'}>
              <FormInput
                placeholder={mode === 'edit' ? '변경 시 입력' : '비밀번호 확인'}
                type='password'
                value={form.loginPswdConfirm}
                onChange={e =>
                  setForm(prev => ({ ...prev, loginPswdConfirm: e.target.value }))
                }
              />
              {pswdConfirmError && (
                <p className='mt-1 text-sm text-red-500'>{pswdConfirmError}</p>
              )}
            </FormField>
          </FormRow>
          <FormRow rowType='custom' dlClass='grid-cols-[120px_1fr]'>
            <FormField label='사용자구분'>
              <FormSelect
                optionLabel='label'
                optionValue='value'
                options={[{ label: '선택', value: '' }, ...hpCustDivOptions]}
                placeholder='선택'
                value={form.hpCustDiv}
                onChange={e => setForm(prev => ({ ...prev, hpCustDiv: e.value ?? '' }))}
              />
            </FormField>
          </FormRow>
          <FormRow rowType='custom' dlClass='grid-cols-[120px_1fr]'>
            <FormField label='사용자이름'>
              <FormInput
                placeholder='사용자이름'
                value={form.loginNm}
                onChange={e => setForm(prev => ({ ...prev, loginNm: e.target.value }))}
              />
            </FormField>
          </FormRow>
          <FormRow rowType='custom' dlClass='grid-cols-[120px_1fr]'>
            <FormField label='휴대폰번호'>
              <InputMask
                autoClear={false}
                className='w-full'
                mask='999-9999-9999'
                placeholder='xxx-xxxx-xxxx'
                value={form.loginPersonContact}
                onChange={e =>
                  setForm(prev => ({ ...prev, loginPersonContact: e.value ?? '' }))
                }
              />
              {contactError && (
                <p className='mt-1 text-sm text-red-500'>{contactError}</p>
              )}
            </FormField>
          </FormRow>
          <FormRow rowType='custom' dlClass='grid-cols-[120px_1fr]'>
            <FormField label='사용여부'>
              <FormSelect
                optionLabel='label'
                optionValue='value'
                options={[
                  { label: '사용', value: true },
                  { label: '미사용', value: false },
                ]}
                value={form.useYn}
                onChange={e => setForm(prev => ({ ...prev, useYn: e.value === true }))}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwDlgBodyInner>
    </Dialog>
  )
}
