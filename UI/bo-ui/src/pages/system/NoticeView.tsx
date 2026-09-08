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
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useNoticeView } from '@hooks/system/notice/useNoticeView'
import { TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import React from 'react'
import { useNavigate } from 'react-router-dom'

function Page() {
  const pageTitle = '공지사항관리 상세'
  const navigate = useNavigate()
  const { notice, handleDelete, handleEdit } = useNoticeView()
  const { getSystemCodeName, systemCodes } = useSystemCode(['NT', 'NTSCP'])

  const getNotiTargetName = (etc2Val: string) => {
    const found = (systemCodes['NTSCP'] || []).find(c => c.etc2 === etc2Val)
    return found?.cdNm ?? etc2Val
  }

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
                  {notice.topPutupStartDt} ~ {notice.topPutupEndDt}
                  {notice.popNotiYn ? '/ 팝업공지' : ''}
                </FormText>
              </FormField>
              <FormField label='등록자'>
                <FormText>{notice.creator}</FormText>
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='등록일시'>
                <FormText>
                  {notice.createDtime?.replace('T', ' ').split('.')[0] ?? ''}
                </FormText>
              </FormField>
              <FormField label='제목'>
                <FormText>{notice.notiTitle}</FormText>
              </FormField>
              <FormField label='공지대상'>
                <FormText>
                  {notice.notiTargetCds && notice.notiTargetCds.length > 0
                    ? notice.notiTargetCds.map(getNotiTargetName).join(', ')
                    : '없음'}
                </FormText>
              </FormField>
              <FormField label='대표이미지'>
                {notice.rprsImgFileGrupId ? (
                  <FormFileUploadList
                    attachedFileGroupId={notice.rprsImgFileGrupId}
                    showFileSize={true}
                  />
                ) : (
                  <FormText>없음</FormText>
                )}
              </FormField>
              <FormField label='내용'>
                <FormText>
                  <div dangerouslySetInnerHTML={{ __html: notice.notiCont }} />
                </FormText>
              </FormField>
              <FormField label='첨부파일'>
                {notice.notiAtchFileGrupId ? (
                  <FormFileUploadList
                    attachedFileGroupId={notice.notiAtchFileGrupId}
                    showFileSize={true}
                    showUploadInfo={true}
                  />
                ) : (
                  <FormText>없음</FormText>
                )}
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
              authorities: ['AU_CTM'],
            },
            {
              key: 'edit',
              action: handleEdit,
              authorities: ['AU_CTM'],
            },
          ]}
        />
      </PageContent>
    </>
  )
}

export default Page
