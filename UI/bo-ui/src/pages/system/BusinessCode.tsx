// ID - COMM_BIZCODE
import businessCodeService from '@/core/services/system/businessCode.service'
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
import ApiDataTableSWR from '@components/shared/datatable/ApiDataTableSWR'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useBusinessCodeManagements } from '@hooks/system/businessCode/useBusinessCodeManagements'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useCallback, useEffect, useMemo } from 'react'
import { useLocation } from 'react-router-dom'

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
    handleBusinessCodesLoaded,
    submitForm,
    handleModifyAction,
    handleConfValModifyAction,
  } = useBusinessCodeManagements()

  const pageTitle = '업무기준 코드관리'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const bzCodeTopBtns: DataTableTopBtn[] = useMemo(
    () => [
      { key: 'add', txt: '+ 행 추가', authorities: ['AU_SMM'] },
      { key: 'save', action: handleModifyAction, authorities: ['AU_SMM'] },
    ],
    [handleModifyAction]
  )

  const bzCodeConfValTopBtns: DataTableTopBtn[] = useMemo(
    () => [
      { key: 'add', txt: '+ 행 추가', authorities: ['AU_SMM'] },
      { key: 'save', action: handleConfValModifyAction, authorities: ['AU_SMM'] },
    ],
    [handleConfValModifyAction]
  )

  const { useCodeOptions } = useSystemCode(['BD'])
  const bizTypeOptions = useCodeOptions('BD')

  const gridEmptyMessage = useCallback(() => customEmptyMessageThin(), [])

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
          <div className='w-full gap-x-8 md:grid md:grid-cols-[30%_1fr]'>
            <TwGridBox>
              <ApiDataTableSWR
                api={businessCodeService.getBusinessCodesPage}
                columns={bzColumns1}
                dataKey='uniqueKey'
                params={searchParam}
                selection={selectedBz}
                onSelectionChange={handleBzSelect}
                onValueChange={handleBusinessCodesLoaded}
                emptyMessage={gridEmptyMessage}
                selectionMode='single'
                topBtns={bzCodeTopBtns}
                buttonType={'datatable'}
                scrollable
              />
              {/* ApiDataTable e */}
            </TwGridBox>

            <TwGridBox>
              {/* ApiDataTable s */}
              {selectedBz && !selectedBz.createDtime ? (
                <div className='flex h-full items-center justify-center rounded-md border border-dashed border-gray-300 bg-gray-50 p-8'>
                  <div className='text-center'>
                    <p className='text-sm text-gray-600'>
                      분류코드를 먼저 저장한 후 컬럼을 관리할 수 있습니다.
                    </p>
                    <p className='mt-2 text-xs text-gray-500'>
                      왼쪽 테이블에서 "저장" 버튼을 클릭하세요.
                    </p>
                  </div>
                </div>
              ) : (
                <ApiDataTable
                  apiData={detailsData}
                  columns={bzColumns2}
                  dataKey='uniqueKey'
                  title='업무기준 컬럼관리'
                  emptyMessage={gridEmptyMessage}
                  topBtns={bzCodeConfValTopBtns}
                  buttonType={'datatable'}
                  isHideTotal
                  scrollable
                />
              )}
              {/* ApiDataTable e */}
            </TwGridBox>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
