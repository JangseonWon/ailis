import {
  ApiDataTable,
  FormField,
  FormInput,
  FormList,
  FormRadio,
  FormText,
  PageContent,
  PageHeader,
  PageSearch,
  PageTitle,
  SearchBtns,
} from '@/components'
import type { HpLoginUserResponse } from '@/core/dto/hpLoginUser.dto'
import { DialogType } from '@/core/enums/common.enums'
import useDialog from '@/hooks/shared/useDialog'
import useSettings from '@/hooks/settings/useSettings'
import { useSystemCode } from '@/hooks/shared/useSystemCode'
import dayjs from 'dayjs'
import type { ColumnProps } from 'primereact/column'
import { Button } from 'primereact/button'
import { Dropdown } from 'primereact/dropdown'
import { InputMask } from 'primereact/inputmask'
import { useState } from 'react'
import { useTranslation } from 'react-i18next'

type PageMode = 'default' | 'modify' | 'create'

type FormData = {
  loginNm: string
  loginId: string
  hpCustDiv: string
  loginPersonContact: string
  loginPswd: string
  loginPswdConfirm: string
  useYn: boolean
}

const initialForm: FormData = {
  loginNm: '',
  loginId: '',
  hpCustDiv: '',
  loginPersonContact: '',
  loginPswd: '',
  loginPswdConfirm: '',
  useYn: true,
}

export default function Settings() {
  const { t } = useTranslation('page/Settings')
  const USE_YN_OPTIONS = [
    { label: t('useYn.active'), value: true },
    { label: t('useYn.inactive'), value: false },
  ]
  const [pageMode, setPageMode] = useState<PageMode>('default')
  const [selectedUser, setSelectedUser] = useState<HpLoginUserResponse | null>(null)
  const [formData, setFormData] = useState<FormData>(initialForm)
  const [pswdError, setPswdError] = useState('')
  const [contactError, setContactError] = useState('')

  const [searchLoginNm, setSearchLoginNm] = useState('')
  const [searchLoginId, setSearchLoginId] = useState('')
  const [searchUseYn, setSearchUseYn] = useState('true')

  const { openAlert } = useDialog(DialogType.CustomDlg)
  const { hpLoginUserList, search, handleCreate, handleUpdate } = useSettings()
  const { getSystemCodeName, useCodeOptions } = useSystemCode(['ED'])
  const hpCustDivOptions = useCodeOptions('ED')

  const handleSearch = () => {
    search({
      loginNm: searchLoginNm || undefined,
      loginId: searchLoginId || undefined,
      useYn: searchUseYn !== '' ? searchUseYn === 'true' : undefined,
    })
  }

  const handleReset = () => {
    setSearchLoginNm('')
    setSearchLoginId('')
    setSearchUseYn('true')
    search({ useYn: true })
  }

  const handleRowClick = (e: any) => {
    const user = e.data as HpLoginUserResponse
    setSelectedUser(user)
    setFormData({
      loginNm: user.loginNm || '',
      loginId: user.loginId,
      hpCustDiv: user.hpCustDiv || '',
      loginPersonContact: user.loginPersonContact || '',
      loginPswd: '',
      loginPswdConfirm: '',
      useYn: user.useYn,
    })
    setPswdError('')
    setContactError('')
    setPageMode('modify')
  }

  const handleRegisterClick = () => {
    setSelectedUser(null)
    setFormData(initialForm)
    setPswdError('')
    setContactError('')
    setPageMode('create')
  }

  const handleCancel = () => {
    setPageMode('default')
    setFormData(initialForm)
    setSelectedUser(null)
    setPswdError('')
    setContactError('')
  }

  const handleSave = async () => {
    // 비밀번호 확인 validation
    if (pageMode === 'create' && !formData.loginPswd) {
      setPswdError(t('error.pswdRequired'))
      return
    }
    if (formData.loginPswd && formData.loginPswd !== formData.loginPswdConfirm) {
      setPswdError(t('error.pswdMismatch'))
      return
    }
    setPswdError('')

    const phoneRegex = /^\d{3}-\d{4}-\d{4}$/
    if (formData.loginPersonContact && !phoneRegex.test(formData.loginPersonContact)) {
      setContactError(t('error.contactFormat'))
      return
    }
    setContactError('')

    const command = {
      loginId: formData.loginId,
      loginPswd: formData.loginPswd,
      loginNm: formData.loginNm || undefined,
      hpCustDiv: formData.hpCustDiv || undefined,
      loginPersonContact: formData.loginPersonContact || undefined,
      useYn: formData.useYn,
    }

    try {
      if (pageMode === 'create') {
        await handleCreate(command)
        handleCancel()
      } else if (pageMode === 'modify' && selectedUser) {
        await handleUpdate(selectedUser.hpLoginUserId, command)
        handleCancel()
      }
    } catch (e: any) {
      if (e?.response?.data?.exceptionType === 'DuplicateKeyException') {
        openAlert(t('msg.alert'), t('msg.duplicateId'))
      }
    }
  }

  const columns: ColumnProps[] = [
    {
      header: t('col.loginId'),
      field: 'loginId',
      style: { maxWidth: '130px' },
    },
    {
      header: t('col.hpCustDiv'),
      field: 'hpCustDiv',
      style: { maxWidth: '120px' },
      body: (rowData) => getSystemCodeName('ED', rowData.hpCustDiv),
    },
    {
      header: t('col.loginNm'),
      field: 'loginNm',
      style: { maxWidth: '120px' },
    },
    {
      header: t('col.loginPersonContact'),
      field: 'loginPersonContact',
      style: { maxWidth: '130px' },
    },
    {
      header: t('col.useYn'),
      field: 'useYn',
      style: { maxWidth: '80px' },
      body: (rowData) => (rowData.useYn ? t('useYn.active') : t('useYn.inactive')),
    },
    {
      header: t('col.creator'),
      field: 'creator',
      style: { maxWidth: '120px' },
    },
    {
      header: t('col.createDtime'),
      field: 'createDtime',
      style: { maxWidth: '120px' },
      body: (rowData) =>
        rowData.createDtime ? dayjs(rowData.createDtime).format('YYYY-MM-DD') : '',
    },
  ]

  return (
    <>
      <PageHeader>
        <PageTitle>{t('title')}</PageTitle>
        <PageSearch>
          <div className='flex flex-wrap gap-6'>
            <FormField label={t('search.userId')} className='gap-x-2'>
              <FormInput
                className='max-w-[200px]'
                onChange={(e) => setSearchLoginId(e.target.value)}
                value={searchLoginId}
              />
            </FormField>
            <FormField label={t('search.userName')} className='gap-x-2'>
              <FormInput
                className='max-w-[200px]'
                onChange={(e) => setSearchLoginNm(e.target.value)}
                value={searchLoginNm}
              />
            </FormField>
            <FormField label={t('search.loginStatus')} className='gap-x-2'>
              <FormRadio
                onChange={(e) => setSearchUseYn(e.value)}
                radioItems={[
                  { name: t('radio.available'), key: 'true' },
                  { name: t('radio.unavailable'), key: 'false' },
                ]}
                value={searchUseYn}
              />
            </FormField>
            <SearchBtns onReset={handleReset} onSearch={handleSearch} />
          </div>
        </PageSearch>
      </PageHeader>
      <PageContent className='flex gap-6'>
        <div className='w-[800px] rounded-lg border-gray-130 bg-white pb-5 desktop:w-[1200px]'>
          <div className='space-y-2 px-[30px] py-5'>
            <div className='flex justify-end'>
              <Button severity='secondary' onClick={handleRegisterClick}>
                {t('btn.register')}
              </Button>
            </div>
            <ApiDataTable
              value={hpLoginUserList}
              columns={columns}
              isPaginator
              onRowClick={handleRowClick}
            />
          </div>
        </div>
        <div className='min-h-[600px] min-w-0 flex-1 rounded-lg border-gray-130 bg-white pb-5'>
          <div className='flex h-full flex-col justify-between px-[30px] pt-5'>
            {/* 기본 - row 미선택 */}
            {pageMode === 'default' && (
              <div className='flex h-full items-center justify-center'>
                <p className='text-sm text-gray-400'>{t('msg.selectRow')}</p>
              </div>
            )}

            {/* 수정 / 등록 공통 폼 */}
            {(pageMode === 'modify' || pageMode === 'create') && (
              <div>
                <FormList className='py-[8px] first:pt-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label={t('form.loginNm')}>
                    <FormInput
                      value={formData.loginNm}
                      onChange={(e) => setFormData({ ...formData, loginNm: e.target.value })}
                    />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField
                    styleType={pageMode === 'create' ? 'required' : 'default'}
                    className='gap-x-[30px]'
                    label={t('form.loginId')}
                  >
                    {pageMode === 'modify' ? (
                      <FormText>{formData.loginId}</FormText>
                    ) : (
                      <FormInput
                        value={formData.loginId}
                        onChange={(e) => setFormData({ ...formData, loginId: e.target.value })}
                      />
                    )}
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField
                    styleType='default'
                    className='gap-x-[30px]'
                    label={t('form.hpCustDiv')}
                  >
                    <Dropdown
                      value={formData.hpCustDiv}
                      options={hpCustDivOptions}
                      onChange={(e) => setFormData({ ...formData, hpCustDiv: e.value })}
                      optionLabel='label'
                      optionValue='value'
                      className='w-full'
                    />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField
                    styleType='default'
                    className='gap-x-[30px]'
                    label={t('form.loginPersonContact')}
                  >
                    <div className='flex w-full flex-col gap-1'>
                      <InputMask
                        autoClear={false}
                        className='w-full'
                        mask='999-9999-9999'
                        placeholder='xxx-xxxx-xxxx'
                        value={formData.loginPersonContact}
                        onChange={(e) => {
                          setFormData({ ...formData, loginPersonContact: e.value ?? '' })
                          setContactError('')
                        }}
                      />
                      {contactError && <p className='text-xs text-red-500'>{contactError}</p>}
                    </div>
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField styleType='default' className='gap-x-[30px]' label={t('form.useYn')}>
                    <Dropdown
                      value={formData.useYn}
                      options={USE_YN_OPTIONS}
                      onChange={(e) => setFormData({ ...formData, useYn: e.value })}
                      optionLabel='label'
                      optionValue='value'
                      className='w-full'
                    />
                  </FormField>
                </FormList>
                <FormList className='py-[8px]'>
                  <FormField
                    styleType={pageMode === 'create' ? 'required' : 'default'}
                    className='gap-x-[30px]'
                    label={t('form.loginPswd')}
                  >
                    <FormInput
                      type='password'
                      value={formData.loginPswd}
                      onChange={(e) => {
                        setFormData({ ...formData, loginPswd: e.target.value })
                        setPswdError('')
                      }}
                    />
                  </FormField>
                </FormList>
                <FormList className='py-[8px] last:border-b last:pb-[8px]'>
                  <FormField
                    styleType={pageMode === 'create' ? 'required' : 'default'}
                    className='gap-x-[30px]'
                    label={t('form.loginPswdConfirm')}
                  >
                    <div className='flex w-full flex-col gap-1'>
                      <FormInput
                        type='password'
                        value={formData.loginPswdConfirm}
                        onChange={(e) => {
                          setFormData({ ...formData, loginPswdConfirm: e.target.value })
                          setPswdError('')
                        }}
                      />
                      {pswdError && <p className='text-xs text-red-500'>{pswdError}</p>}
                    </div>
                  </FormField>
                </FormList>
              </div>
            )}

            <div className='mt-5 flex justify-center gap-2'>
              {(pageMode === 'modify' || pageMode === 'create') && (
                <>
                  <Button severity='secondary' onClick={handleCancel}>
                    {t('btn.cancel')}
                  </Button>
                  <Button onClick={handleSave}>{t('btn.save')}</Button>
                </>
              )}
            </div>
          </div>
        </div>
      </PageContent>
    </>
  )
}
