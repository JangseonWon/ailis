// ID - COMM_NOTI_REG
import {
  Form,
  FormCheckboxGroups,
  FormDate,
  FormEditor,
  FormField,
  FormFileInput,
  FormFileMultiInput,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageFormBtns,
  PageTitle,
} from '@components/index'
import { TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'
import { useNavigate } from 'react-router-dom'

function Page() {
  const pageTitle = '공지사항관리 등록'
  const navigate = useNavigate()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <Form>
            <FormRow rowType='half'>
              <FormField label='공지유형' required>
                <FormSelect />
              </FormField>
              <FormField label='게시여부' required>
                <FormSelect />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='상위게시기간' required>
                <FormDate className='max-w-[200px]' />
                ~
                <FormDate className='max-w-[200px]' />
                <FormCheckboxGroups
                  id='check01'
                  inputData={[{ val: '1', txt: '팝업공지' }]}
                />
              </FormField>
              <FormField label='제목' required>
                <FormInput />
              </FormField>
              <FormField label='대표이미지'>
                <FormFileInput />
              </FormField>
              <FormField label='내용' required>
                <FormEditor />
              </FormField>
              <FormField label='첨부파일'>
                <FormFileMultiInput />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>

        {/* PageFormBtns s */}
        <PageFormBtns
          btnsList={[
            {
              key: 'cancel',
              action: () => {
                navigate(`/system/Notice`)
              },
            },
            {
              key: 'save',
              action: () => {
                navigate(`/system/Notice`)
              },
            },
          ]}
        />
        {/* PageFormBtns e */}
      </PageContent>
    </>
  )
}

export default Page
