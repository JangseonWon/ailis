// ID - COMM_BATCH_RSLT
import {
  ApiDataTableSWR,
  Form,
  FormDlgSearch,
  FormField,
  FormRow,
  FormSelect,
  FormTerm,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import { useBatchResult } from '@hooks/system/batch/useBatchResult'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const {
    pageTitle,
    values,
    handleChange,
    submitForm,
    searchParam,
    handleInitializeSearch,
    dtColumns,
    rowClassName,
    bdOptions,
    batchService,
    dateRange,
    setDateRange,
  } = useBatchResult()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname, pageTitle])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='담당자'>
                <FormDlgSearch
                  dialogType={DialogType.UserSearchDlg}
                  name='picId'
                  value={values.picId}
                  onChange={handleChange}
                  valueField='userId'
                />
              </FormField>
              <FormField label='작업종류'>
                <FormSelect
                  name='bzDivCd'
                  value={values.bzDivCd ?? ''}
                  onChange={handleChange}
                  options={bdOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='실행기간'>
                <FormTerm
                  startName='startDtime'
                  endName='endDtime'
                  startValue={values.startDtime}
                  endValue={values.endDtime}
                  onChange={handleChange}
                  // presets={['1주일', '2주일']}
                  presets={[]}
                  selectedPreset={dateRange}
                  onPresetChange={setDateRange}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            submitForm={submitForm}
            initialize={handleInitializeSearch}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTableSWR
            api={batchService.getBatchRunList}
            params={searchParam}
            columns={dtColumns}
            emptyMessage={customEmptyMessageThin()}
            rowClassName={rowClassName}
            isPaginator
            dataKey={'batchResultId'}
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
