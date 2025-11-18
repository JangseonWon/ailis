// ID - COMM_USER_REG
import {
  Form,
  FormChips,
  FormDate,
  FormDlgSearch,
  FormField,
  FormInput,
  FormPhoneNum,
  FormRow,
  FormSelect,
  PageContent,
  PageFormBtns,
  PageTitle,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import React from 'react'
import { useNavigate } from 'react-router-dom'

function Page() {
  const pageTitle = '사용자 등록'
  const navigate = useNavigate()

  const AddRoleDlg = useDialog(DialogType.AddRoleDlg)

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='사용자 아이디'>
                <FormInput />
              </FormField>
              <FormField label='이름'>
                <FormInput />
              </FormField>
              <FormField label='영문이름'>
                <FormInput />
              </FormField>
              <FormField label='부서명'>
                <FormDlgSearch
                  dialogType={DialogType.DepartmentSearchDlg}
                  disabled
                />
              </FormField>
              <FormField label='직급'>
                <FormSelect />
              </FormField>
              <FormField label='직책'>
                <FormSelect />
              </FormField>
              <FormField label='국가'>
                <FormSelect />
              </FormField>
              <FormField label='언어'>
                <FormSelect />
              </FormField>
              <FormField label='이메일 주소'>
                <FormInput />
              </FormField>
              <FormField label='휴대폰 번호'>
                <FormPhoneNum />
              </FormField>
              <FormField label='업무용 휴대폰 번호'>
                <FormPhoneNum />
              </FormField>
              <FormField label='사무실 전화번호'>
                <FormPhoneNum />
              </FormField>
              <FormField label='직원구분'>
                <FormSelect />
              </FormField>
              <FormField label='사용자 상태'>
                <FormSelect />
              </FormField>
              <FormField label='로그인 가능 여부'>
                <FormSelect />
              </FormField>
              <FormField label='입사일'>
                <FormDate />
              </FormField>
              <FormField label='퇴사일'>
                <FormDate />
              </FormField>
              <FormField label='마지막 로그인 일시'>
                <FormInput disabled />
              </FormField>
              <FormField label='기본역할'>
                <FormSelect />
              </FormField>
              <FormField label='추가역할'>
                <Button
                  severity='danger'
                  type='button'
                  outlined
                  onClick={() => {
                    AddRoleDlg.openDialog()
                  }}
                >
                  추가
                </Button>
                <FormChips chipsList={[{ txt: '내부관리자' }]} />
              </FormField>
              <FormField label='사원번호'>
                <FormInput />
              </FormField>
              <FormField label='비고'>
                <FormInput />
              </FormField>
            </FormRow>
          </Form>
          {/* SearchForm e */}
        </TwPgContentInner>

        {/* PageFormBtns s */}
        <PageFormBtns
          btnsList={[
            {
              key: 'cancel',
              action: () => {
                navigate(`/system/User`)
              },
            },
            {
              key: 'save',
              action: () => {
                navigate(`/system/UserDetail`)
              },
            },
          ]}
          btnsLList={[
            {
              key: 'sub',
              txt: '비밀번호 초기화',
            },
          ]}
        />
        {/* PageFormBtns e */}
      </PageContent>
    </>
  )
}

export default Page
