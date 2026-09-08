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
import FormFileInputTest from '@components/shared/form/FormFileInputTest'
import FormFileMultiInputTest from '@components/shared/form/FormFileMultiInputTest'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useNoticeDetail } from '@hooks/system/notice/useNoticeDetail'
import { TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Button } from 'primereact/button'
import { Chip } from 'primereact/chip'
import React from 'react'
import { useNavigate } from 'react-router-dom'

function Page() {
  const { openAlert } = useDialog(DialogType.CustomDlg)
  const {
    formik,
    isEditMode,
    //대표 이미지
    rprsImgExistingFiles,
    handleRprsImgChange,
    handleRprsImgDeleteSuccess,
    // 첨부파일 관련
    atchExistingFiles,
    handleAtchFileChange,
    handleAtchFileDeleteSuccess,
    // 공지대상 관련
    notiTargetCds,
    handleOpenTargetDlg,
    handleTargetRemove,
  } = useNoticeDetail()

  const navigate = useNavigate()
  const pageTitle = isEditMode ? '공지사항관리 수정' : '공지사항관리 등록'

  const { useCodeOptions, systemCodes } = useSystemCode(['NT', 'NTSCP'])
  const noticeTypeOptions = useCodeOptions('NT')

  const getNotiTargetName = (etc2Val: string) => {
    const found = (systemCodes['NTSCP'] || []).find(c => c.etc2 === etc2Val)
    return found?.cdNm ?? etc2Val
  }

  // 내부(BO_ALL) 대상이 포함되면 팝업공지 옵션 자체를 숨김(내부 공지는 팝업 개념 없음)
  const isInternalOnly = notiTargetCds.includes('BO_ALL')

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
                  }
                  onChange={e =>
                    formik.setFieldValue(
                      'topPutupStartDt',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : undefined
                    )
                  }
                  className='max-w-[200px]'
                />
                ~
                <FormDate
                  name='topPutupEndDt'
                  value={
                    formik.values.topPutupEndDt
                      ? dayjs(formik.values.topPutupEndDt).toDate()
                      : null
                  }
                  onChange={e =>
                    formik.setFieldValue(
                      'topPutupEndDt',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : undefined
                    )
                  }
                  className='max-w-[200px]'
                />
                {!isInternalOnly && (
                  <FormCheckboxGroups
                    name='popNotiYn'
                    value={formik.values.popNotiYn ? ['true'] : []}
                    onChange={e => {
                      const isChecked = e.value.includes('true')
                      formik.setFieldValue('popNotiYn', isChecked)
                    }}
                    inputData={[{ val: 'true', txt: '팝업공지' }]}
                  />
                )}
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
              <FormField label='공지대상' required>
                <div className='flex flex-wrap items-center gap-2'>
                  {notiTargetCds.map(cd => (
                    <Chip
                      key={cd}
                      label={getNotiTargetName(cd)}
                      removable
                      onRemove={_e => {
                        handleTargetRemove(cd)
                        return true
                      }}
                    />
                  ))}
                  <Button
                    label='+ 추가'
                    size='small'
                    type='button'
                    onClick={handleOpenTargetDlg}
                  />
                </div>
              </FormField>
              <FormField label='대표이미지' required={formik.values.popNotiYn}>
                <FormFileInputTest
                  allowedExtensions={['jpg', 'jpeg', 'png', 'gif']}
                  maxSize={5}
                  name='rprsImgFile'
                  existingFiles={rprsImgExistingFiles}
                  onFileChange={handleRprsImgChange}
                  onError={error => openAlert('오류', error)}
                  onDeleteSuccess={handleRprsImgDeleteSuccess}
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
                <FormFileMultiInputTest
                  name='notiAtchFiles'
                  existingFiles={atchExistingFiles}
                  onFileChange={handleAtchFileChange}
                  onError={error => openAlert('오류', error)}
                  onDeleteSuccess={handleAtchFileDeleteSuccess}
                  maxSize={50}
                  maxCount={10}
                  allowedExtensions={['pdf']}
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
              authorities: ['AU_CTM'],
            },
          ]}
        />
      </PageContent>
    </>
  )
}

export default Page
