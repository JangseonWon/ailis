// ID - COMM_NOTI_VIEW
import {
  Form,
  FormField,
  FormRow,
  FormText,
  PageContent,
  PageFormBtns,
  PageTitle,
} from '@components/index'
import { useNoticeView } from '@hooks/system/notice/useNoticeView'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'
import { useNavigate } from 'react-router-dom'
import dayjs from 'dayjs'

function Page() {
  const pageTitle = '공지사항관리 상세'
  const navigate = useNavigate()
  const { notice, handleDelete, handleEdit } = useNoticeView()
  const { getSystemCodeName } = useSystemCode(['NT'])

  if (!notice) {
    return <div>Loading...</div>
  }

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <Form>
            <FormRow rowType='half'>
              <FormField label='공지유형'>
                <FormText>
                  {getSystemCodeName('NT', notice.notiTypeCd)}
                </FormText>
              </FormField>
              <FormField label='게시여부'>
                <FormText>{notice.putupYn ? 'Y' : 'N'}</FormText>
              </FormField>
              <FormField label='상위게시기간'>
                <FormText>
                  {notice.topPutupStartDt} ~ {notice.topPutupEndDt} /
                  {notice.popNotiYn ? '팝업공지' : ''}
                </FormText>
              </FormField>
              <FormField label='등록자'>
                <FormText>{notice.creator}</FormText>
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='등록일시'>
                <FormText>{dayjs(notice.createDtime).format('YYYY-MM-DD HH:mm')}</FormText>
              </FormField>
              <FormField label='제목'>
                <FormText>{notice.notiTitle}</FormText>
              </FormField>
              <FormField label='대표이미지'>
                <FormText>{notice.rprsImgFileGrupNo}</FormText>
              </FormField>
              <FormField label='내용'>
                <FormText>
                  <div dangerouslySetInnerHTML={{ __html: notice.notiCont }} />
                </FormText>
              </FormField>
              <FormField label='첨부파일'>
                <FormText>{notice.notiAtchFileGrupNo}</FormText>
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>

        <PageFormBtns
          btnsList={[
            {
              key: 'cancel',
              txt: '목록',
              action: () => navigate('/system/Notice'),
            },
            {
              key: 'del',
              action: handleDelete,
            },
            {
              key: 'edit',
              action: handleEdit,
            },
          ]}
        />
      </PageContent>
    </>
  )
}

export default Page
