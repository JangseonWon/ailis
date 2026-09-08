// ID - CUST_SALES_TARGET
import { FormAutoInput, FormInput, FormSelect } from '@/components'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@/components'
import { salesTargetService } from '@/core/services/api/salesTarget.service'
import testRequestService from '@/core/services/tst/testRequest.service'
import { useSalesTarget } from '@hooks/api/useSalesTarget'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '고객매출목표'

  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const {
    yearColumns,
    monthColumns,
    yearSearchForm,
    directAcctDisplay,
    empUserDisplay,
    handleAcctAutoComp,
    handleEmpUserAutoComp,
    handleSearch,
    handleReset,
    emptyMessage,
    mergedSearchParam,
    mergedMonthSearchParam,
    selectedTarget,
    handleSelectionChange,
    handleTableValueChange,
    yearBtns,
    monthBtns,
    salsTeamCdOptions,
  } = useSalesTarget()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='년도'>
                <FormDate
                  name='year'
                  view='year'
                  dateFormat='yy'
                  value={dayjs(yearSearchForm.values.year).toDate()}
                  onChange={res =>
                    yearSearchForm.setFieldValue('year', res.value ?? null)
                  }
                />
              </FormField>
              <FormField label='직접거래처'>
                <FormAutoInput
                  name='custCd'
                  value={directAcctDisplay}
                  onChange={handleAcctAutoComp}
                  apiService={
                    testRequestService.getDirectAcctCdNmAutoCompleteList
                  }
                  searchParamKey='directAcctCdNm'
                  displayField='directAcctNm'
                  itemTemplate={item =>
                    `${item.directAcctCd} - ${item.directAcctNm}`
                  }
                />
              </FormField>
            </FormRow>
            <FormRow rowType='half'>
              <FormField label='영업팀'>
                <FormSelect
                  name='salsTeamCd'
                  value={yearSearchForm.values.salsTeamCd}
                  options={salsTeamCdOptions}
                  onChange={yearSearchForm.handleChange}
                  optionValue='value'
                  optionLabel='label'
                />
              </FormField>
              <FormField label='담당영업'>
                <FormAutoInput
                  name='empUserIdNm'
                  value={empUserDisplay}
                  onChange={handleEmpUserAutoComp}
                  apiService={testRequestService.getSalsPicAutoCompleteList}
                  searchParamKey='empUserIdNm'
                  displayField='empUserNm'
                  itemTemplate={item => `${item.empUserId} - ${item.empUserNm}`}
                  placeholder='담당영업 검색'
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
                api={salesTargetService.getSalesTargets}
                params={mergedSearchParam}
                columns={yearColumns}
                emptyMessage={emptyMessage}
                scrollHeight='590px'
                dataKey='rowId'
                title='매출 목표'
                topBtns={yearBtns}
                isHideTotal
                selection={selectedTarget}
                selectionMode='single'
                onSelectionChange={handleSelectionChange}
              />
              {/* ApiDataTable e */}
            </TwGridBox>

            <TwGridBox>
              {/* ApiDataTable s */}
              <ApiDataTable
                api={salesTargetService.getSalesTargetDetails}
                params={mergedMonthSearchParam}
                columns={monthColumns}
                emptyMessage={emptyMessage}
                scrollHeight='590px'
                dataKey='rowId'
                groupRowsBy='month'
                rowGroupMode='rowspan'
                topBtns={monthBtns}
                isHideTotal
                onValueChange={handleTableValueChange}
                buttonType='datatable'
              />
              {/* ApiDataTable e */}
            </TwGridBox>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
