// ID - COMM_BIZCODE
import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import {customEmptyMessage} from '@components/shared/datatable/customTemplate'
import {usePageHistoryStore} from '@store/usePageHistoryStore'
import {TwDivLine, TwPgContentInner} from '@utils/tw-list-guide'
import React, {useEffect, useMemo} from 'react'
import {useLocation} from 'react-router-dom'
import {useSystemCode} from "@hooks/shared/useSystemCode";
import {useBusinessCodeManagements} from "@hooks/system/businessCode/useBusinessCodeManagements";
import {DataTableTopBtn} from "@components/shared/datatable/DataTableTopBtns";
import ApiDataTableSWR from "@components/shared/datatable/ApiDataTableSWR";
import businessCodeService from "@/core/services/system/businessCode.service";

function Page() {
  const {
    values,
    searchParam,
    useYnOptions,
    bzColumns1,
    bzColumns2,
    selectedBz,
    detailsData,
    handleChange,
    handleSearchDeptChange,
    handleInitializeSearch,
    handleSearchYnTypeChange,
    handleBzSelect,
    submitForm,
    handleModifyAction,
    handleConfValModifyAction
  } = useBusinessCodeManagements()

  const pageTitle = '업무기준 코드관리'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const bzCodeTopBtns: DataTableTopBtn[] = useMemo(
      () => [
        { key: 'add', txt: '+ 행 추가' },
        { key: 'save', action: handleModifyAction },
      ],
      [handleModifyAction]
  )

  const bzCodeConfValTopBtns: DataTableTopBtn[] = useMemo(
      () => [
        { key: 'add', txt: '+ 행 추가' },
        { key: 'save', action: handleConfValModifyAction },
      ],
      [handleConfValModifyAction]
  )


  const { useCodeOptions } = useSystemCode(['BD'])
  const bizTypeOptions = useCodeOptions('BD');

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  return (
      <>
        <PageTitle pageTitle={pageTitle} />
        <PageContent type='list'>
          <TwPgContentInner>
            {/* SearchForm s */}
            <Form>
              <FormRow rowType='half'>
                <FormField label='업무구분'>
                  <FormSelect
                      name='bizTypeCd'
                      value={values.bizType}
                      onChange={e => handleSearchDeptChange(e)}
                      options={bizTypeOptions}
                      optionLabel='label'
                      optionValue='value'
                  />
                </FormField>
                <FormField label='사용여부'>
                  <FormSelect
                      name='useYN'
                      value={values.useYn}
                      options={useYnOptions}
                      onChange={e => handleSearchYnTypeChange(e)}
                      optionLabel='label'
                      optionValue='value'
                  />
                </FormField>
              </FormRow>
              <FormRow>
                <FormField label='검색어'>
                  <FormInput
                      name='cateNm'
                      value={values.cateNm}
                      onChange={handleChange}
                  />
                </FormField>
              </FormRow>
            </Form>

            <SearchFormBtns
                initialize={handleInitializeSearch}
                submitForm={submitForm}
            />
          </TwPgContentInner>

          <TwDivLine />

          <TwPgContentInner>
            <div className='w-full gap-x-8 md:grid md:grid-cols-[560px_1fr]'>
              <ApiDataTableSWR
                  api={businessCodeService.getBusinessCodesPage}
                  columns={bzColumns1}
                  dataKey='uniqueKey'
                  params={searchParam}
                  selection={selectedBz}
                  onSelectionChange={handleBzSelect}
                  emptyMessage={customEmptyMessage()}
                  selectionMode='single'
                  topBtns={bzCodeTopBtns}
                  buttonType={'datatable'}
                  scrollable
              />
              {/* ApiDataTable e */}

              {/* ApiDataTable s */}
              <ApiDataTable
                  apiData={detailsData}
                  columns={bzColumns2}
                  dataKey='uniqueKey'
                  title='업무기준 컬럼관리'
                  emptyMessage={customEmptyMessage()}
                  topBtns={bzCodeConfValTopBtns}
                  buttonType={'datatable'}
                  isHideTotal
                  scrollable
              />
              {/* ApiDataTable e */}
            </div>
          </TwPgContentInner>
        </PageContent>
      </>
  )
}

export default Page
