// ID - COMM_TMPL
import {
  ApiDataTable,
  ApiDataTableSWR,
  Form,
  FormBtns,
  FormEditor,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@/components'
import { tempDtData } from '@/pages/temp/temp.constants'
import { useTemplateManagement } from '@hooks/system/template/useTemplateManagement'
import React from 'react'
import { customEmptyMessage } from '@/components/shared/datatable/customTemplate'
import ContentTitle from '@/components/shared/layout/ContentTitle'
import { TwDivLine, TwPgContentInner } from '@/utils/tw-list-guide'

function Page() {
  const {
    pageTitle,
    searchParams,
    apiParams,
    handleSearchChange,
    handleInitializeSearch,
    submitSearch,
    dtColumns,
    dtColumns2,
    smsEmailTmplMgmtService,
    selectedTemplate,
    handleTemplateSelect,
    topBtns,
    formBtns,
    formData,
    formMode,
    handleFormChange,
    handleFormSelectChange,
    templateTypeOptions,
    templateTypeSearchOptions,
    useYnOptions,
    useYnSearchOptions,
    handleTemplatesLoaded,
    setRefreshTable,
    replacementKeywordsOptions,
  } = useTemplateManagement()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='템플릿 유형'>
                <FormSelect
                  name='tmplDivCd'
                  value={searchParams.tmplDivCd}
                  onChange={e => handleSearchChange(e)}
                  options={templateTypeSearchOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
              <FormField label='사용여부'>
                <FormSelect
                  name='useYn'
                  value={searchParams.useYn}
                  onChange={e => handleSearchChange(e)}
                  options={useYnSearchOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            initialize={handleInitializeSearch}
            submitForm={submitSearch}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='w-full gap-x-8 md:grid md:grid-cols-[400px_1fr]'>
            {/* ApiDataTableSWR s */}
            <ApiDataTableSWR
              api={smsEmailTmplMgmtService.getTemplates}
              columns={dtColumns}
              dataKey='tmplId'
              emptyMessage={customEmptyMessage()}
              params={apiParams}
              onRefreshReady={setRefreshTable}
              selectionMode='single'
              selection={selectedTemplate}
              onSelectionChange={handleTemplateSelect}
              onValueChange={handleTemplatesLoaded}
              topBtns={topBtns}
              isPaginator
            />
            {/* ApiDataTableSWR e */}

            <div className='space-y-4'>
              <div className='flex items-end justify-between'>
                <PageSubTitle>템플릿 설정</PageSubTitle>
                <FormBtns btnsList={formBtns} />
              </div>
              <div className='h-[1px] w-full bg-grid-brd' />
              <div className='grid grid-cols-[1fr_260px] gap-x-4'>
                <div className='space-y-4'>
                  <ContentTitle>템플릿 내용</ContentTitle>
                  {formData && (
                    <Form
                      key={
                        formMode === 'add' ? 'add' : selectedTemplate?.tmplId
                      }
                    >
                      <FormRow
                        dlClass='grid grid-cols-[20%_30%_20%_30%]'
                        rowType='custom'
                      >
                        <FormField label='템플릿유형' required>
                          <FormSelect
                            name='tmplDivCd'
                            value={formData.tmplDivCd}
                            onChange={e =>
                              handleFormSelectChange('tmplDivCd', e.value)
                            }
                            options={templateTypeOptions}
                            optionLabel='label'
                            optionValue='value'
                          />
                        </FormField>
                        <FormField label='사용여부' required>
                          <FormSelect
                            name='useYn'
                            value={formData.useYn}
                            onChange={e =>
                              handleFormSelectChange('useYn', e.value)
                            }
                            options={useYnOptions}
                            optionLabel='label'
                            optionValue='value'
                          />
                        </FormField>
                      </FormRow>
                      <FormRow
                        dlClass='grid grid-cols-[20%_80%]'
                        rowType='custom'
                      >
                        <FormField label='템플릿명' required>
                          <FormInput
                            name='tmplTitle'
                            value={formData.tmplTitle || ''}
                            onChange={handleFormChange}
                          />
                        </FormField>
                        <FormField label='내용' required>
                          <FormEditor
                            name='tmplCont'
                            value={formData.tmplCont}
                            onTextChange={e =>
                              handleFormSelectChange('tmplCont', e.htmlValue)
                            }
                          />
                        </FormField>
                      </FormRow>
                    </Form>
                  )}
                </div>
                <div className='space-y-4'>
                  <ContentTitle>치환문자목록</ContentTitle>
                  <ApiDataTable
                    value={replacementKeywordsOptions}
                    columns={dtColumns2}
                    dataKey='value'
                    emptyMessage={customEmptyMessage()}
                    scrollHeight={
                      replacementKeywordsOptions?.length > 0
                        ? '380px'
                        : undefined
                    }
                    isHideTotal
                  />
                </div>
              </div>
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
