// ID - TST_REQ_DOC_MNG
import testDocumentService from '@/core/services/tst/testDocument.service'
import {
  ApiDataTable,
  FileEmbedViewer,
  Form,
  FormBtns,
  FormField,
  FormFileInput,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import FormFileInputTest from '@components/shared/form/FormFileInputTest'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useTestDocumentManagement } from '@hooks/tst/testDocument/useTestDocumentManagement'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useCallback, useEffect, useState } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '검사의뢰 서류'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const { openAlert } = useDialog(DialogType.CustomDlg)

  const [activeIndex, setActiveIndex] = useState<number>(0)

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const {
    saveType,
    setIsFileChanged,
    setIsEngFileChanged,
    detailFiles,
    setDetailFiles,
    detailEngFiles,
    setDetailEngFiles,
    setUploadFiles,
    setUploadEngFiles,
    testDocumentOptions,
    dtColumns,
    searchValues,
    searchHandleChange,
    formik,
    searchSubmitForm,
    submitForm,
    handleResetWithState,
    apiParams,
    selectedDoc,
    handleSelectedRow,
    handleRegister,
    handleDelete,
  } = useTestDocumentManagement()

  const emptyMessage = useCallback(() => customEmptyMessageThin(), [])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='서류구분'>
                <FormSelect
                  name='docDivCd'
                  options={testDocumentOptions}
                  value={searchValues.docDivCd}
                  onChange={searchHandleChange}
                  optionLabel='label'
                  optionValue='value'
                  defaultOption={true}
                  defaultValue={undefined}
                />
              </FormField>
              <FormField label='서류코드/서류명'>
                <FormInput
                  name='keyword'
                  value={searchValues.keyword ?? ''}
                  onChange={searchHandleChange}
                  placeholder='서류코드 또는 서류명(한글/영문) 입력'
                  enterAction={searchSubmitForm}
                  onFocus={e => e.target.select()}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            initialize={handleResetWithState}
            submitForm={searchSubmitForm}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[60%_1fr] gap-8'>
            <div className='space-y-4'>
              {/* ApiDataTable s */}
              <ApiDataTable
                api={testDocumentService.getTestDocumnets}
                columns={dtColumns}
                dataKey='docCd'
                emptyMessage={emptyMessage}
                scrollHeight='440px'
                scrollable
                height='440px'
                params={apiParams}
                selectionMode='single'
                selection={selectedDoc}
                onSelectionChange={handleSelectedRow}
                topBtns={[
                  {
                    key: 'add',
                    action: handleRegister,
                    authorities: ['AU_BOM'],
                  },
                  { key: 'del', action: handleDelete, authorities: ['AU_BOM'] },
                ]}
                isHideTotal
              />
              {/* ApiDataTable e */}
              <div className='flex justify-end'>
                <FormBtns
                  btnsList={[
                    {
                      key: 'save',
                      action: submitForm,
                      authorities: ['AU_BOM'],
                    },
                  ]}
                />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField
                    label='서류코드'
                    error={formik.touched.docCd && formik.errors.docCd}
                    required
                  >
                    <FormInput
                      name='docCd'
                      value={formik.values.docCd}
                      onChange={formik.handleChange}
                      disabled={saveType === 'edit'}
                    />
                  </FormField>
                  <FormField
                    label='서류구분'
                    error={formik.touched.docDivCd && formik.errors.docDivCd}
                    required
                  >
                    <FormSelect
                      name='docDivCd'
                      value={formik.values.docDivCd}
                      onChange={formik.handleChange}
                      options={testDocumentOptions}
                      optionLabel='label'
                      optionValue='value'
                    />
                  </FormField>
                </FormRow>
                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField label='한글명'>
                    <FormInput
                      name='docNm'
                      value={formik.values.docNm}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='한글파일'>
                    <FormFileInputTest
                      maxSize={10}
                      allowedExtensions={['pdf']}
                      name='docFileId'
                      onFileChange={file => {
                        if (!file) {
                          return
                        }

                        setUploadFiles(file)
                        setIsFileChanged(true)
                      }}
                      onError={err => {
                        openAlert('오류', err)
                      }}
                      onDeleteSuccess={() => {
                        setDetailFiles([])
                        setIsFileChanged(true)
                        formik.setFieldValue('docFileId', undefined)
                      }}
                      existingFiles={detailFiles}
                    />
                  </FormField>
                  <FormField label='영문명'>
                    <FormInput
                      name='docEngNm'
                      value={formik.values.docEngNm}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='영문파일'>
                    <FormFileInputTest
                      maxSize={10}
                      allowedExtensions={['pdf']}
                      name='docEngFileId'
                      onFileChange={file => {
                        if (!file) {
                          return
                        }

                        setUploadEngFiles(file)
                        setIsEngFileChanged(true)
                      }}
                      onError={err => {
                        openAlert('오류', err)
                      }}
                      onDeleteSuccess={() => {
                        setDetailEngFiles([])
                        setIsEngFileChanged(true)
                        formik.setFieldValue('docEngFileId', undefined)
                      }}
                      existingFiles={detailEngFiles}
                    />
                  </FormField>
                </FormRow>
              </Form>
            </div>
            <div className='space-y-4'>
              <TabView
                activeIndex={activeIndex}
                onTabChange={e => setActiveIndex(e.index)}
              >
                <TabPanel contentClassName='px-4 h-[600px]' header='한글'>
                  <FileEmbedViewer
                    emptyMessage='한글 파일이 없습니다.'
                    fileGroupId={formik.values.docFileId}
                    height='100%'
                    width='100%'
                  />
                </TabPanel>
                <TabPanel contentClassName='px-4 h-[600px]' header='영문'>
                  <FileEmbedViewer
                    emptyMessage='영문 파일이 없습니다.'
                    fileGroupId={formik.values.docEngFileId}
                    height='100%'
                    width='100%'
                  />
                </TabPanel>
              </TabView>
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
