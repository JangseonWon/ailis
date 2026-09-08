// ID - COMM_USER_REG
import {
  Form,
  FormDate,
  FormDlgSearch,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageFormBtns,
  PageTitle,
} from '@components/index'
import { DialogType } from '@/core/enums/shared/common.enums'
import { useUserDetailManagement } from '@/hooks/system/user/useUserDetailManagement'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import React from 'react'
import dayjs from "dayjs";

function Page() {
  const {
    pageTitle,
    user,
    isLoading,
    isEditMode,
    systemCodes,
    additionalRoleDisplay,
    password,
    passwordConfirm,
    setPassword,
    setPasswordConfirm,
    handleChange,
    setFieldValue,
    handleOpenRoleDialog,
    handleSave,
    handleNavigateToList,
  } = useUserDetailManagement()

  if (isLoading) {
    return <div>Loading...</div>
  }

  if (!user) {
    return <div>User not found or failed to load.</div>
  }

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <Form>
            <FormRow rowType='half'>
              <FormField label='사용자 아이디' required={!isEditMode}>
                <FormInput name='userId' value={user.userId || ''} onChange={handleChange} disabled={isEditMode} />
              </FormField>
              <FormField label='이름' required={true}>
                <FormInput name='userNm' value={user.userNm || ''} onChange={handleChange} />
              </FormField>
              <FormField label='영문이름'>
                  <FormInput name='userEngNm' value={user.userEngNm || ''} onChange={handleChange} />
              </FormField>
              <FormField label='부서명'>
                <FormDlgSearch
                  dialogType={DialogType.DepartmentSearchDlg}
                  onSelect={(dept) => {
                    setFieldValue('deptCd', dept.deptCd)
                    setFieldValue('dept', dept)
                  }}
                  value={user.dept?.deptNm || user.deptCd}
                  displayValue={user.dept?.deptNm}
                />
              </FormField>
              <FormField label='직급'>
                  <FormSelect
                      name='ofpoCd'
                      options={systemCodes.OP || []}
                      value={(systemCodes.OP || []).find(c => c.cd === user.ofpoCd)}
                      onChange={e => setFieldValue('ofpoCd', e.value.cd)}
                      optionLabel="cdNm"
                      placeholder="선택"
                  />
              </FormField>
              <FormField label='직책'>
                  <FormSelect
                      name='jbpoCd'
                      options={systemCodes.JP || []}
                      value={(systemCodes.JP || []).find(c => c.cd === user.jbpoCd)}
                      onChange={e => setFieldValue('jbpoCd', e.value.cd)}
                      optionLabel="cdNm"
                      placeholder="선택"
                  />
              </FormField>
              <FormField label='국가'>
                  <FormSelect
                      name='natnCd'
                      options={systemCodes.UN || []}
                      value={(systemCodes.UN || []).find(c => c.cd === user.natnCd)}
                      onChange={e => setFieldValue('natnCd', e.value.cd)}
                      optionLabel="cdNm"
                      placeholder="선택"
                  />
              </FormField>
              <FormField label='언어'>
                  <FormSelect
                      name='langTypeCd'
                      options={systemCodes.LG || []}
                      value={(systemCodes.LG || []).find(c => c.cd === user.langTypeCd)}
                      onChange={e => setFieldValue('langTypeCd', e.value.cd)}
                      optionLabel="cdNm"
                      placeholder="선택"
                  />
              </FormField>
              <FormField label='이메일 주소'>
                  <FormInput name='emailAddr' type='email' value={user.emailAddr || ''} onChange={handleChange} />
              </FormField>
              <FormField label='휴대폰 번호'>
                  <FormInput name='moblPhno' value={user.moblPhno || ''} onChange={handleChange} />
              </FormField>
              <FormField label='업무용 휴대폰 번호'>
                  <FormInput name='bzMoblPhno' value={user.bzMoblPhno || ''} onChange={handleChange} />
              </FormField>
              <FormField label='사무실 전화번호'>
                  <FormInput name='offcTelNo' value={user.offcTelNo || ''} onChange={handleChange} />
              </FormField>
              <FormField label='직원구분' required={true}>
                <FormSelect
                  name='emplDivCd'
                  options={systemCodes.ED || []}
                  value={(systemCodes.ED || []).find(c => c.cd === user.emplDivCd)}
                  onChange={e => setFieldValue('emplDivCd', e.value.cd)}
                  optionLabel="cdNm"
                  placeholder="선택"
                />
              </FormField>
              <FormField label='사용자 상태' required={true}>
                <FormSelect
                  name='userStat'
                  options={systemCodes.ES || []}
                  value={(systemCodes.ES || []).find(c => c.cd === user.userStat)}
                  onChange={e => setFieldValue('userStat', e.value.cd)}
                  optionLabel="cdNm"
                  placeholder="선택"
                />
              </FormField>
              <FormField label='로그인 가능 여부' required={true}>
                  <FormSelect
                      name='loginPossYn'
                      value={user.loginPossYn}
                      onChange={e => setFieldValue('loginPossYn', e.value)}
                      options={[{ label: '가능', value: true }, { label: '불가능', value: false }]}
                      optionLabel="label"
                  />
              </FormField>
              <FormField label='입사일' required={true}>
                  <FormDate
                    name='ecnyDt'
                    value={user.ecnyDt ? new Date(user.ecnyDt) : null}
                    onChange={e => setFieldValue('ecnyDt', e.value)}
                  />
              </FormField>
              <FormField label='퇴사일'>
                  <FormDate
                    name='lcnyDt'
                    value={user.lcnyDt ? new Date(user.lcnyDt) : null}
                    onChange={e => setFieldValue('lcnyDt', e.value)}
                  />
              </FormField>
              <FormField label='마지막 로그인 일시'>
                  <FormInput
                    value={user.lastLoginDtime ? dayjs(user.lastLoginDtime).format('YYYY-MM-DD HH:mm:ss') : ''}
                    disabled
                  />
              </FormField>
              <FormField label='기본역할'>
                <FormSelect
                  name='basicRoleCd'
                  options={systemCodes.RO || []}
                  value={(systemCodes.RO || []).find(c => c.cd === user.basicRoleCd)}
                  onChange={e => setFieldValue('basicRoleCd', e.value.cd)}
                  optionLabel="cdNm"
                  placeholder="선택"
                />
              </FormField>
              <FormField label='추가역할'>
                <div className='flex items-center gap-2'>
                  <FormInput value={additionalRoleDisplay} disabled />
                  <Button severity='danger' type='button' outlined onClick={handleOpenRoleDialog}>
                    추가
                  </Button>
                </div>
              </FormField>
              <FormField label='사원번호'>
                  <FormInput name='empNo' value={user.empNo || ''} onChange={handleChange} />
              </FormField>
              <FormField label='비고'>
                <FormInput name='remark' value={user.remark || ''} onChange={handleChange} />
              </FormField>
              <FormField label='비밀번호' required={!isEditMode}>
                <FormInput
                  type='password'
                  name='password'
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  placeholder={isEditMode ? '변경 시에만 입력' : ''}
                />
              </FormField>
              <FormField label='비밀번호 확인' required={!isEditMode}>
                <FormInput
                  type='password'
                  name='passwordConfirm'
                  value={passwordConfirm}
                  onChange={e => setPasswordConfirm(e.target.value)}
                  placeholder={isEditMode ? '변경 시에만 입력' : ''}
                />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>

        <PageFormBtns
          btnsList={[
            { key: 'cancel', action: handleNavigateToList, txt: '목록' },
            { key: isEditMode ? 'edit' : 'save', action: handleSave, authorities: ['AU_SMM'] },
          ]}
          btnsLList={[]}
        />
      </PageContent>
    </>
  )
}

export default Page
