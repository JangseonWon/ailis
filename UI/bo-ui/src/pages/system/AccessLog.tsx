// ID - COMM_LOG_ACC
import { ApiDataTableSWR, FormDate, FormSelectBtns } from '@/components'
import { useAccessLogManagement } from '@/hooks/system/accesslog/useAccessLogManagement'
import {
  Form,
  FormField,
  FormInput,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const {
    formik,
    pageTitle,
    dtColumns,
    dtColumns2,
    values,
    searchParam,
    handleChange,
    handleInitialize,
    dateRange,
    handleDateRangeChange,
    accessLogService,
    selectedUserId,
    selectedLog,
    handleRowSelect,
    handleSubmit,
  } = useAccessLogManagement()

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
              <FormField label='사용자명'>
                <FormInput
                  name='userNm'
                  value={values.userNm ?? ''}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='접속일자'>
                <FormSelectBtns
                  value={dateRange}
                  options={['1주일', '2주일']}
                  onChange={handleDateRangeChange}
                />
                <FormDate
                  name='startDate'
                  value={values.startDate ? new Date(values.startDate) : null}
                  onChange={e =>
                    formik.setFieldValue(
                      'startDate',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : undefined
                    )
                  }
                />
                ~
                <FormDate
                  name='endDate'
                  value={values.endDate ? new Date(values.endDate) : null}
                  onChange={e =>
                    formik.setFieldValue(
                      'endDate',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : undefined
                    )
                  }
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            submitForm={handleSubmit}
            initialize={handleInitialize}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-2 gap-8'>
            {/* ApiDataTable s */}
            <ApiDataTableSWR
              api={accessLogService.getLoginLogs}
              params={searchParam}
              columns={dtColumns}
              emptyMessage={customEmptyMessageThin()}
              isPaginator
              dataKey='loginLogId'
              selection={selectedLog}
              onRowSelect={handleRowSelect}
              onRowUnselect={handleRowSelect}
              selectionMode='single'
            />
            {/* ApiDataTable e */}

            <div className='mt-[38px]'>
              {/* ApiDataTable s */}
              <ApiDataTableSWR
                key={selectedUserId ?? 'empty'}
                api={accessLogService.getLoginLogsByUserId}
                params={
                  selectedUserId
                    ? {
                        ...searchParam,
                        pathUserId: selectedUserId,
                      }
                    : undefined
                }
                columns={dtColumns2}
                emptyMessage={customEmptyMessageThin()}
                isHideTotal
                isPaginator
                dataKey='loginLogId'
                allowApiCall={!!selectedUserId}
              />
              {/* ApiDataTable e */}
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
