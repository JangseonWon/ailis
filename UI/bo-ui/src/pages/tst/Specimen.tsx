// ID - TST_SPCM_MNG
import specimenService from '@/core/services/tst/specimen.service'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { useSpecimen } from '@hooks/tst/specimen/useSpecimen'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { useEffect, useMemo } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '검체'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname, pageHistoryUpdate])

  // Custom Hook
  const {
    selectedSpecimen,
    searchForm,
    formik,
    isNew,
    spcmCateOptions,
    mergedSearchParam,
    searchSpcmCateOptions,
    dtColumns,
    gridEmptyMessage,
    handleSearch,
    handleReset,
    topBtns,
    formBtns,
    handleSelectionChange,
    handleNullableFieldChange,
    handleSelectChange,
  } = useSpecimen()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='검체명'>
                <FormInput
                  name='spcmNm'
                  value={searchForm.values.spcmNm}
                  onChange={searchForm.handleChange}
                  placeholder='검체명 입력'
                  enterAction={handleSearch}
                  onFocus={e => e.target.select()}
                />
              </FormField>
              <FormField label='분류'>
                <FormSelect
                  name='spcmCateCd'
                  optionLabel='label'
                  optionValue='value'
                  options={searchSpcmCateOptions}
                  placeholder='분류 선택'
                  showClear
                  value={searchForm.values.spcmCateCd}
                  onChange={e =>
                    searchForm.formik.setFieldValue('spcmCateCd', e.value || '')
                  }
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns initialize={handleReset} submitForm={handleSearch} />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[70%_1fr] gap-8'>
            <TwGridBox>
              {/* ApiDataTable s */}
              <ApiDataTable
                api={specimenService.getSpecimens}
                params={mergedSearchParam}
                columns={dtColumns}
                emptyMessage={gridEmptyMessage}
                isHideTotal
                scrollHeight='440px'
                dataKey='spcmCd'
                title='검체목록'
                selection={selectedSpecimen}
                selectionMode='single'
                topBtns={topBtns}
                onSelectionChange={handleSelectionChange}
              />
              {/* ApiDataTable e */}
            </TwGridBox>

            <TwGridBox>
              <div className='flex items-end justify-between'>
                <PageSubTitle>상세정보</PageSubTitle>
                <FormBtns btnsList={formBtns} />
              </div>

              {/* 상세 폼 */}
              <Form>
                <FormRow dlClass='grid-cols-[100px_1fr]' rowType='custom'>
                  <FormField
                    error={formik.touched.spcmCd && formik.errors.spcmCd}
                    label='검체코드'
                    required
                  >
                    <FormInput
                      disabled={!isNew}
                      name='spcmCd'
                      value={formik.values.spcmCd}
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                      placeholder='검체코드 입력'
                    />
                  </FormField>

                  <FormField
                    error={
                      formik.touched.spcmCateCd && formik.errors.spcmCateCd
                    }
                    label='분류'
                  >
                    <FormSelect
                      name='spcmCateCd'
                      optionLabel='label'
                      optionValue='value'
                      options={spcmCateOptions}
                      placeholder='분류 선택'
                      showClear
                      value={formik.values.spcmCateCd}
                      onBlur={formik.handleBlur}
                      onChange={handleSelectChange('spcmCateCd')}
                    />
                  </FormField>

                  <FormField
                    error={formik.touched.spcmNm && formik.errors.spcmNm}
                    label='검체명(한글)'
                    required
                  >
                    <FormInput
                      name='spcmNm'
                      value={formik.values.spcmNm}
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                      placeholder='검체명(한글) 입력'
                    />
                  </FormField>

                  <FormField
                    error={
                      formik.touched.spcmEngNm && formik.errors.spcmEngNm
                    }
                    label='검체명(영문)'
                    required
                  >
                    <FormInput
                      name='spcmEngNm'
                      value={formik.values.spcmEngNm}
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                      placeholder='검체명(영문) 입력'
                    />
                  </FormField>

                  <FormField
                    error={
                      formik.touched.spcmAbbrNm && formik.errors.spcmAbbrNm
                    }
                    label='검체약어명'
                  >
                    <FormInput
                      name='spcmAbbrNm'
                      value={formik.values.spcmAbbrNm || ''}
                      onBlur={formik.handleBlur}
                      onChange={handleNullableFieldChange('spcmAbbrNm')}
                      placeholder='검체약어명 입력'
                    />
                  </FormField>

                  <FormField
                    error={
                      formik.touched.spcmEngAbbrNm &&
                      formik.errors.spcmEngAbbrNm
                    }
                    label='검체영문약어명'
                  >
                    <FormInput
                      name='spcmEngAbbrNm'
                      value={formik.values.spcmEngAbbrNm || ''}
                      onBlur={formik.handleBlur}
                      onChange={handleNullableFieldChange('spcmEngAbbrNm')}
                      placeholder='검체영문약어명 입력'
                    />
                  </FormField>
                </FormRow>
              </Form>
            </TwGridBox>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
