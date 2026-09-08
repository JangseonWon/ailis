import { FormSelect } from '@/components'
import {
  ApiDataTableSWR,
  Form,
  FormField,
  FormInput,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useBatchManagement } from '@hooks/system/batch/useBatchManagement'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'

function Page() {
  const {
    pageTitle,
    values,
    handleChange,
    submitForm,
    searchParam,
    handleInitializeSearch,
    dtColumns,
    btnsList,
    batchService,
    useYnOptions,
    selectedBatchJob,
    setSelectedBatchJob,
    bdOptions,
  } = useBatchManagement()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          <Form>
            <FormRow rowType='half'>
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
              <FormField label='사용여부'>
                <FormSelect
                  name='useYn'
                  value={values.useYn ?? ''}
                  onChange={handleChange}
                  options={useYnOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='작업명'>
                <FormInput
                  name='batchJobNm'
                  value={values.batchJobNm ?? ''}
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
          <ApiDataTableSWR
            api={batchService.getBatchJobs}
            params={searchParam}
            columns={dtColumns}
            dataKey='batchJobId'
            emptyMessage={customEmptyMessageThin()}
            isPaginator
            selectionMode='single'
            selection={selectedBatchJob}
            onSelectionChange={e => setSelectedBatchJob(e.value)}
            metaKeySelection={false}
            topBtns={btnsList}
          />
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
