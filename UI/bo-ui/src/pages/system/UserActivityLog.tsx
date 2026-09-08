// ID - COMM_LOG_ACT
import { ApiDataTableSWR, FormDate, FormSelectBtns } from '@/components'
import { useActionLogManagement } from '@/hooks/system/actionlog/useActionLogManagement'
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
    values,
    searchParam,
    handleChange,
    submitForm,
    handleInitialize,
    dateRange,
    handleDateRangeChange,
    actionLogService,
  } = useActionLogManagement()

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
            <FormRow>
              <FormField label='화면명'>
                <FormInput
                  name='programPath'
                  value={values.programPath ?? ''}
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
            api={actionLogService.searchActionLogs}
            params={searchParam}
            columns={dtColumns}
            emptyMessage={customEmptyMessageThin()}
            isPaginator
            dataKey='actionLogId'
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
