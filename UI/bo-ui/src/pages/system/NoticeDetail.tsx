import {
  Form,
  FormCheckboxGroups,
  FormDate,
  FormEditor,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageFormBtns,
  PageTitle,
} from '@components/index'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useNoticeDetail } from '@hooks/system/notice/useNoticeDetail'
import { TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import React from 'react'
import { useNavigate } from 'react-router-dom'

function Page() {
  const { formik, isEditMode } = useNoticeDetail()
  const navigate = useNavigate()
  const pageTitle = isEditMode ? '공지사항관리 수정' : '공지사항관리 등록'

  const { useCodeOptions } = useSystemCode(['NT'])
  const noticeTypeOptions = useCodeOptions('NT')

  const putupYnOptions = [
    { label: '게시', value: true },
    { label: '미게시', value: false },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <Form>
            <FormRow rowType='half'>
              <FormField
                label='공지유형'
                required
                error={formik.touched.notiTypeCd && formik.errors.notiTypeCd}
              >
                <FormSelect
                  name='notiTypeCd'
                  value={formik.values.notiTypeCd}
                  onChange={formik.handleChange}
                  options={noticeTypeOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
              <FormField
                label='게시여부'
                required
                error={formik.touched.putupYn && formik.errors.putupYn}
              >
                <FormSelect
                  name='putupYn'
                  value={formik.values.putupYn}
                  onChange={formik.handleChange}
                  options={putupYnOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='상위게시기간'>
                <FormDate
                  name='topPutupStartDt'
                  value={
                    formik.values.topPutupStartDt
                      ? dayjs(formik.values.topPutupStartDt).toDate()
                      : null
                  } // Convert string to Date object
                  onChange={e =>
                    formik.setFieldValue(
                      'topPutupStartDt',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : undefined
                    )
                  } // Convert Date to string
                  className='max-w-[200px]'
                />
                ~
                <FormDate
                  name='topPutupEndDt'
                  value={
                    formik.values.topPutupEndDt
                      ? dayjs(formik.values.topPutupEndDt).toDate()
                      : null
                  } // Convert string to Date object
                  onChange={e =>
                    formik.setFieldValue(
                      'topPutupEndDt',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : undefined
                    )
                  } // Convert Date to string
                  className='max-w-[200px]'
                />
                <FormCheckboxGroups
                  name='popNotiYn'
                  value={formik.values.popNotiYn ? ['true'] : []}
                  onChange={e => {
                    const isChecked = e.value.includes('true')
                    formik.setFieldValue('popNotiYn', isChecked)
                  }}
                  inputData={[{ val: 'true', txt: '팝업공지' }]}
                />
              </FormField>
              <FormField
                label='제목'
                required
                error={formik.touched.notiTitle && formik.errors.notiTitle}
              >
                <FormInput
                  name='notiTitle'
                  value={formik.values.notiTitle}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='대표이미지'>
                <FormInput
                  name='rprsImgFileGrupNo'
                  type='number'
                  value={formik.values.rprsImgFileGrupNo?.toString() || ''}
                  onChange={e => {
                    const value = e.target.value
                    formik.setFieldValue(
                      e.target.name,
                      value === '' ? undefined : parseInt(value)
                    )
                  }}
                  placeholder='대표이미지 파일 그룹 번호를 입력하세요.'
                />
              </FormField>
              <FormField
                label='내용'
                required
                error={formik.touched.notiCont && formik.errors.notiCont}
              >
                <FormEditor
                  name='notiCont'
                  value={formik.values.notiCont}
                  onTextChange={e =>
                    formik.setFieldValue('notiCont', e.htmlValue ?? '')
                  }
                />
              </FormField>
              <FormField label='첨부파일'>
                <FormInput
                  name='notiAtchFileGrupNo'
                  type='number'
                  value={formik.values.notiAtchFileGrupNo?.toString() || ''}
                  onChange={e => {
                    const value = e.target.value
                    formik.setFieldValue(
                      e.target.name,
                      value === '' ? undefined : parseInt(value)
                    )
                  }}
                  placeholder='첨부파일 그룹 번호를 입력하세요.'
                />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>

        <PageFormBtns
          btnsList={[
            {
              key: 'cancel',
              action: () => navigate(-1),
            },
            {
              key: 'save',
              action: formik.handleSubmit,
            },
          ]}
        />
      </PageContent>
    </>
  )
}

export default Page
