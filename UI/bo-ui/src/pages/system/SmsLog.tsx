// ID - SYS_SMS_LOG
import { ApiDataTableSWR, FormDate, FormSelectBtns } from '@/components'
import { SmsLogResponse } from '@/core/dto/system/smslog.dto'
import { useSmsLogManagement } from '@/hooks/system/smslog/useSmsLogManagement'
import {
  Form,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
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
    dtTopBtns,
    values,
    searchParam,
    handleChange,
    setFieldValue,
    submitForm,
    handleInitialize,
    dateRange,
    handleDateRangeChange,
    handleRowSelect,
    sendSuccYnOptions,
    smsLogService,
  } = useSmsLogManagement()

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
              <FormField label='수진자명'>
                <FormInput
                  name='patNm'
                  value={values.patNm ?? ''}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='발송일자'>
                <FormSelectBtns
                  value={dateRange}
                  options={['1주일', '2주일']}
                  onChange={handleDateRangeChange}
                />
                <FormDate
                  name='startDate'
                  value={values.startDate ? new Date(values.startDate) : null}
                  onChange={e =>
                    setFieldValue(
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
                    setFieldValue(
                      'endDate',
                      e.value ? dayjs(e.value).format('YYYY-MM-DD') : undefined
                    )
                  }
                />
              </FormField>
            </FormRow>
            <FormRow rowType='half'>
              <FormField label='고객명'>
                <FormInput
                  name='custNm'
                  value={values.custNm ?? ''}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='전송성공여부'>
                <FormSelect
                  name='sendSuccYn'
                  value={values.sendSuccYn}
                  onChange={e => setFieldValue('sendSuccYn', e.value)}
                  options={sendSuccYnOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
            </FormRow>
            <FormRow rowType='full'>
              <FormField label='SMS내용'>
                <FormInput
                  name='smsMsg'
                  value={values.smsMsg ?? ''}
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
            api={smsLogService.searchSmsLogs}
            params={searchParam}
            columns={dtColumns}
            topBtns={dtTopBtns}
            emptyMessage={customEmptyMessageThin()}
            isPaginator
            dataKey='smLogId'
            onRowClick={e => handleRowSelect(e.data as SmsLogResponse)}
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
