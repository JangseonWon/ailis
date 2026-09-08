// ID - TST_SPCM_CNTN_MNG
import { FileEmbedViewer } from '@/components'
import tstContainerService from '@/core/services/tst/tstContainer.service'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormField,
  FormInput,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import FormFileInputTest from '@components/shared/form/FormFileInputTest'
import { useSpecimenContainer } from '@hooks/tst/specimenContainer/useSpecimenContainer'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'

import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '검체용기'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const {
    formik,
    searchForm,
    handleSearch,
    handleReset,
    dtColumns,
    selectedSpe,
    topBtns,
    formBtns,
    mergedSearchParam,
    handleSelectionChange,
    emptyMessage,
    setIsFileChanged,
    detailFiles,
    setUploadFiles,
    setDetailFiles,
  } = useSpecimenContainer()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow>
              <FormField label='용기명'>
                <FormInput
                  name='cntnNm'
                  value={searchForm.values.cntnNm}
                  onChange={searchForm.handleChange}
                  enterAction={handleSearch}
                  onFocus={e => e.target.select()}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns initialize={handleReset} submitForm={handleSearch} />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[60%_1fr] gap-8'>
            <div className='space-y-4'>
              {/* ApiDataTable s */}
              <ApiDataTable
                api={tstContainerService.getContainers}
                params={mergedSearchParam}
                columns={dtColumns}
                emptyMessage={emptyMessage}
                isHideTotal
                scrollHeight='440px'
                dataKey='spcmCntnCd'
                selection={selectedSpe}
                selectionMode='single'
                topBtns={topBtns}
                onSelectionChange={handleSelectionChange}
              />
              {/* ApiDataTable e */}
              <div className='flex justify-end'>
                <FormBtns btnsList={formBtns} />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                  <FormField
                    error={
                      formik.touched.spcmCntnCd && formik.errors.spcmCntnCd
                    }
                    label='용기코드'
                    required
                  >
                    <FormInput
                      name='spcmCntnCd'
                      value={formik.values.spcmCntnCd}
                      onChange={formik.handleChange}
                      disabled={!!selectedSpe}
                    />
                  </FormField>
                  <FormField label='한글명' required>
                    <FormInput
                      name='cntnNm'
                      value={formik.values.cntnNm}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='영문명' required>
                    <FormInput
                      name='cntnEngNm'
                      value={formik.values.cntnEngNm}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='용기 이미지'>
                    <FormFileInputTest
                      allowedExtensions={['jpg', 'jpeg', 'png', 'gif']}
                      maxSize={5}
                      name='cntnFileId'
                      onFileChange={file => {
                        if (!file) {
                          return
                        }

                        setUploadFiles(file)
                        setIsFileChanged(true)
                      }}
                      onDeleteSuccess={() => {
                        setDetailFiles([])
                        setIsFileChanged(true)
                        formik.setFieldValue('cntnFileId', undefined)
                      }}
                      existingFiles={detailFiles}
                    />
                  </FormField>
                </FormRow>
              </Form>
            </div>
            <div className='space-y-4 p-4'>
              <div className='h-[600px]'>
                <FileEmbedViewer
                  emptyMessage='파일이 없습니다.'
                  fileId={detailFiles[0]?.attachedFileId}
                  height='100%'
                  pdfOptions='#navpanes=0'
                  type={detailFiles[0]?.mimeType}
                  width='100%'
                  className={'max-h-full max-w-full object-contain'}
                />
              </div>
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
