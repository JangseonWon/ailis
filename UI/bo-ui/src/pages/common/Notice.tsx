// ID - COMM_USER_NTCN
import { ApiDataTableSWR } from '@/components'
import {
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelectBtns,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useNoticeManagement } from '@hooks/common/useNoticeManagement'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'

function Page() {
  const {
    pageTitle,
    dtColumns,
    values,
    searchParam,
    topBtns,
    handleChange,
    setFieldValue,
    submitForm,
    selectedRows,
    setSelectedRows,
    commonService,
    dateRange,
    handleDateRangeChange,
    handleInitialize,
  } = useNoticeManagement()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='요청일'>
                <FormSelectBtns
                  value={dateRange}
                  options={['1주일', '2주일']}
                  onChange={handleDateRangeChange}
                />
                <FormDate
                  name='startDate'
                  value={values.startDate ? new Date(values.startDate) : null}
                  onChange={e =>
                    handleChange({ target: { name: 'startDate', value: e.value } })
                  }
                />
                ~
                <FormDate
                  name='endDate'
                  value={values.endDate ? new Date(values.endDate) : null}
                  onChange={e =>
                    handleChange({ target: { name: 'endDate', value: e.value } })
                  }
                />
              </FormField>
              <FormField label='읽음여부'>
                <FormRadioGroups
                  name='readYn'
                  value={String(values.readYn ?? 'null')}
                  onChange={e => {
                    const v = e.value
                    setFieldValue(
                      'readYn',
                      v === 'true' ? true : v === 'false' ? false : null
                    )
                  }}
                  inputData={[
                    { val: 'null', txt: '전체' },
                    { val: 'true', txt: '읽음' },
                    { val: 'false', txt: '읽지않음' },
                  ]}
                />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='등록자'>
                <FormInput
                  name='creator'
                  value={values.creator ?? ''}
                  onChange={handleChange}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            submitForm={submitForm}
            initialize={handleInitialize}
          />
          {/* SearchForm e */}
        </TwPgContentInner>
        <TwDivLine />
        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTableSWR
            api={commonService.getNotifications}
            params={searchParam}
            columns={dtColumns}
            dataKey='userNtcnId'
            emptyMessage={customEmptyMessageThin()}
            selection={selectedRows}
            onSelectionChange={e => setSelectedRows(e.value)}
            topBtns={topBtns}
            isPaginator
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
