// ID - CUST_REQ_LIST
import { FormAutoInput } from '@/components'
import { customerBillService } from '@/core/services/bill/customerBill.service'
import testRequestService from '@/core/services/tst/testRequest.service'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { useRequestDetails } from '@hooks/bill/useRequestDetails'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Column } from 'primereact/column'
import { ColumnGroup } from 'primereact/columngroup'
import { Row } from 'primereact/row'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '의뢰내역서'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const {
    billColumns,
    requestColumns,
    emptyMessage,
    searchForm,
    topBtns,
    selectedBill,
    handleSelectionChange,
    salesOfficeOptions,
    handleSearch,
    handleReset,
    handleAcctAutoComp,
    directAcctDisplay,
    clCdOptions,
    requestData,
    requestTotals,
    billListTotals,
    handleBillValueChange,
    searchBill,
    handlePrint,
    mergedSearchParam,
  } = useRequestDetails()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='청구구분'>
                <FormSelect
                  name='clcdYn'
                  value={searchForm.values.clcdYn}
                  options={clCdOptions}
                  optionLabel='label'
                  optionValue='value'
                  defaultValue='CLCD_Y'
                  disabled
                />
              </FormField>
              <FormField label='청구기준일'>
                <FormDate
                  name='startDt'
                  value={dayjs(searchForm.values.startDt).toDate()}
                  onChange={res =>
                    searchForm.setFieldValue('startDt', res.value ?? null)
                  }
                />
                ~
                <FormDate
                  name='endDt'
                  value={dayjs(searchForm.values.endDt).toDate()}
                  onChange={res =>
                    searchForm.setFieldValue('endDt', res.value ?? null)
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
              <FormField label='영업소'>
                <FormSelect
                  name='branchCd'
                  value={searchForm.values.branchCd}
                  onChange={searchForm.handleChange}
                  options={salesOfficeOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns initialize={handleReset} submitForm={handleSearch} />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[40%_1fr] gap-8'>
            <TwGridBox>
              {/* ApiDataTable s */}
              <ApiDataTable
                api={customerBillService.getDemandList}
                params={mergedSearchParam}
                columns={billColumns}
                emptyMessage={emptyMessage}
                isHideTotal
                scrollHeight='590px'
                dataKey='demandId'
                selection={selectedBill}
                selectionMode='multiple'
                onSelectionChange={handlePrint}
                title='청구리스트'
                topBtns={topBtns}
                selectedRowKey={searchBill?.demandId}
                selectedRowClassName='bg-green-100'
                onRowClick={e => handleSelectionChange(e.data)}
                onValueChange={handleBillValueChange}
                footerColumnGroup={
                  <ColumnGroup>
                    <Row>
                      <Column colSpan={6} />
                      <Column
                        footer={billListTotals.stndPrice.toLocaleString()}
                        footerStyle={{ textAlign: 'right' }}
                        style={{ minWidth: '130px' }}
                      />
                      <Column
                        footer={billListTotals.supval.toLocaleString()}
                        footerStyle={{ textAlign: 'right' }}
                        style={{ minWidth: '130px' }}
                      />
                      <Column
                        footer={billListTotals.addtax.toLocaleString()}
                        footerStyle={{ textAlign: 'right' }}
                        style={{ minWidth: '130px' }}
                      />
                      <Column
                        footer={billListTotals.demandCharge.toLocaleString()}
                        footerStyle={{ textAlign: 'right' }}
                        style={{ minWidth: '150px' }}
                      />
                      <Column
                        footer={billListTotals.discountAmt.toLocaleString()}
                        footerStyle={{ textAlign: 'right' }}
                        style={{ minWidth: '130px' }}
                      />
                      <Column colSpan={9} />
                    </Row>
                  </ColumnGroup>
                }
              />
              {/* ApiDataTable e */}
            </TwGridBox>

            <TwGridBox>
              <div className='mt-[38px]'>
                {/* ApiDataTable s */}
                <ApiDataTable
                  apiData={requestData}
                  columns={requestColumns}
                  emptyMessage={emptyMessage}
                  isHideTotal
                  scrollHeight='590px'
                  dataKey='uniqueKey'
                  footerColumnGroup={
                    <ColumnGroup>
                      <Row>
                        <Column colSpan={8} />
                        <Column
                          footer={requestTotals.stndPrice.toLocaleString()}
                          footerStyle={{ textAlign: 'right' }}
                        />
                        <Column
                          footer={requestTotals.supval.toLocaleString()}
                          footerStyle={{ textAlign: 'right' }}
                        />
                        <Column
                          footer={requestTotals.closingAddtax.toLocaleString()}
                          footerStyle={{ textAlign: 'right' }}
                        />
                        <Column
                          footer={requestTotals.closingSpecialCharge.toLocaleString()}
                          footerStyle={{ textAlign: 'right' }}
                        />
                        <Column colSpan={3} />
                      </Row>
                    </ColumnGroup>
                  }
                />
                {/* ApiDataTable e */}
              </div>
            </TwGridBox>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
