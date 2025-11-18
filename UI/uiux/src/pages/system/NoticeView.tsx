// ID - COMM_NOTI_VIEW
import {
  Form,
  FormField,
  FormFileUploadList,
  FormRow,
  FormText,
  PageContent,
  PageFormBtns,
  PageTitle,
} from '@components/index'
import { TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'
import { useNavigate } from 'react-router-dom'

function Page() {
  const pageTitle = '공지사항관리 상세'
  const navigate = useNavigate()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <Form>
            <FormRow rowType='half'>
              <FormField label='공지유형'>
                <FormText>공지유형</FormText>
              </FormField>
              <FormField label='게시여부'>
                <FormText>Y</FormText>
              </FormField>
              <FormField label='상위게시기간'>
                <FormText>2025.08.01 ~ 2025. 08.31 / 팝업공지</FormText>
              </FormField>
              <FormField label='등록부서'>
                <FormText>영업본부</FormText>
              </FormField>
              <FormField label='등록자'>
                <FormText>김영업</FormText>
              </FormField>
              <FormField label='등록일시'>
                <FormText>2025-07-20 14:29</FormText>
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='제목'>
                <FormText>공지사항 제목 노출영역입니다.</FormText>
              </FormField>
              <FormField label='대표이미지'>
                <FormText>20250720_이미지파일명.jpg</FormText>
              </FormField>
              <FormField label='내용'>
                <FormText>
                  공지사항 내용 노출 영역입니다.
                  <br />
                  공지사항 내용 노출 영역입니다.
                  <br />
                  공지사항 내용 노출 영역입니다.
                  <br />
                  공지사항 내용 노출 영역입니다.
                  <br />
                  <br />
                  <br />
                  공지사항 내용 노출 영역입니다.
                  <br />
                  공지사항 내용 노출 영역입니다.
                  <br />
                  공지사항 내용 노출 영역입니다.
                </FormText>
              </FormField>
              <FormField label='첨부파일'>
                <FormFileUploadList
                  fileData={[
                    { id: '1', name: '20250720_첨부파일.pdf' },
                    { id: '1', name: '20250720_첨부파일.pdf' },
                    { id: '1', name: '20250720_첨부파일첨부파일첨부파일.pdf' },
                  ]}
                />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>

        {/* PageFormBtns s */}
        <PageFormBtns
          btnsList={[
            {
              key: 'cancel',
              txt: '목록',
              action: () => {
                navigate(`/system/Notice`)
              },
            },
            {
              key: 'edit',
              action: () => {
                navigate(`/system/NoticeDetail`)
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
