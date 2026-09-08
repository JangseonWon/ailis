// ID - CUST_BILL_REG
import { customerBillService } from '@/core/services/bill/customerBill.service'
import customerService from '@/core/services/customer/customer.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormBtns,
  FormCheckboxGroups,
  FormDate,
  FormField,
  FormRow,
  FormSelect,
  FormTextarea,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { useCustomerBill } from '@hooks/bill/useCustomerBill'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Column } from 'primereact/column'
import { ColumnGroup } from 'primereact/columngroup'
import { ProgressBar } from 'primereact/progressbar'
import { Row } from 'primereact/row'
import React, { useEffect, useMemo } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '국내거래처 청구 관리'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const {
    dtColumns,
    dtColumns2,
    emptyMessage,
    searchParam,
    selectedRow,
    checkboxSelection,
    setCheckboxSelection,
    custCdNmDisplay,
    salesOfficeOptions,
    demandTypeOptions,
    searchValues,
    setSearchFieldValue,
    processedDemandData,
    processedRequestData,
    requestSearchParam,
    formik,
    printPageInputData,
    printPageValue,
    handlePrintPageChange,
    custCdNmAutoCompleteHandleChange,
    handleRowSelected,
    handleSearchChange,
    handleReset,
    submitSearchForm,
    listbtns,
    handlePrint,
    handlePreview,
    handleDemandMemoCellEditComplete,
    handleRequestClosingMemoCellEditComplete,
    handleRequestExcelDownload,
    isSalesSlipSyncing,
    salesSlipProgress,
  } = useCustomerBill()

  const demandTotals = useMemo(
    () => ({
      stndPrice: processedDemandData.reduce(
        (s, r) => s + (r.stndPrice ?? 0),
        0
      ),
      supval: processedDemandData.reduce((s, r) => s + (r.supval ?? 0), 0),
      addtax: processedDemandData.reduce((s, r) => s + (r.addtax ?? 0), 0),
      demandCharge: processedDemandData.reduce(
        (s, r) => s + (r.demandCharge ?? 0),
        0
      ),
      // row 할인금액 컬럼과 동일한 규칙: 기준수가 0이면 할인 0
      discount: processedDemandData.reduce(
        (s, r) =>
          s +
          ((r.stndPrice ?? 0) > 0
            ? (r.stndPrice ?? 0) - (r.demandCharge ?? 0)
            : 0),
        0
      ),
    }),
    [processedDemandData]
  )

  const footerGroup = (
    <ColumnGroup>
      <Row>
        <Column colSpan={6} />
        <Column
          footer={demandTotals.stndPrice.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
          style={{ minWidth: '130px' }}
        />
        <Column
          footer={demandTotals.supval.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
          style={{ minWidth: '130px' }}
        />
        <Column
          footer={demandTotals.addtax.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
          style={{ minWidth: '130px' }}
        />
        <Column
          footer={demandTotals.demandCharge.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
          style={{ minWidth: '150px' }}
        />
        <Column
          footer={demandTotals.discount.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
          style={{ minWidth: '130px' }}
        />
        <Column colSpan={9} />
      </Row>
    </ColumnGroup>
  )

  return (
    <>
      {isSalesSlipSyncing && (
        <div className='fixed inset-0 z-[999] flex items-center justify-center bg-black/40'>
          <div className='flex w-[520px] flex-col gap-4 rounded-xl bg-white p-8 shadow-xl'>
            <p className='text-center text-sm leading-relaxed text-gray-700'>
              매출전표를 생성 중입니다. 잠시만 기다려 주세요.
            </p>
            {salesSlipProgress.total > 0 ? (
              <>
                <ProgressBar
                  value={Math.round(
                    (salesSlipProgress.current / salesSlipProgress.total) * 100
                  )}
                />
                <p className='text-center text-xs text-gray-500'>
                  {salesSlipProgress.current} / {salesSlipProgress.total}건
                </p>
              </>
            ) : (
              <ProgressBar mode='indeterminate' />
            )}
          </div>
        </div>
      )}
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='청구구분'>
                <FormSelect
                  name='clcdYn'
                  options={demandTypeOptions}
                  value={searchValues.clcdYn}
                  onChange={handleSearchChange}
                  optionLabel='label'
                  optionValue='value'
                  placeholder='선택'
                />
              </FormField>
              <FormField label='청구기간'>
                <FormDate
                  name='startDt'
                  value={
                    searchValues.startDt
                      ? dayjs(searchValues.startDt).toDate()
                      : null
                  }
                  onChange={res =>
                    setSearchFieldValue(
                      'startDt',
                      res.value
                        ? dayjs(res.value as Date).format('YYYY-MM-DD')
                        : ''
                    )
                  }
                />
                ~
                <FormDate
                  name='endDt'
                  value={
                    searchValues.endDt
                      ? dayjs(searchValues.endDt).toDate()
                      : null
                  }
                  onChange={res =>
                    setSearchFieldValue(
                      'endDt',
                      res.value
                        ? dayjs(res.value as Date).format('YYYY-MM-DD')
                        : ''
                    )
                  }
                />
              </FormField>
              <FormField label='거래처코드/명'>
                <FormAutoInput
                  name='custCdNm'
                  value={custCdNmDisplay}
                  onChange={custCdNmAutoCompleteHandleChange}
                  apiService={customerService.getCustCdNmAutoCompleteList}
                  searchParamKey='custCdNm'
                  displayField='custNm'
                  itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                  placeholder='고객코드 또는 고객명 입력'
                />
              </FormField>
              <FormField label='영업소'>
                <FormSelect
                  name='branchCd'
                  options={salesOfficeOptions}
                  value={searchValues.branchCd}
                  onChange={handleSearchChange}
                  optionLabel='label'
                  optionValue='value'
                  placeholder='선택'
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            submitForm={submitSearchForm}
            initialize={handleReset}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div
            className={`grid ${searchValues.clcdYn === 'CLCD_Y' ? 'grid-cols-[70%_1fr]' : 'grid-cols-1'} gap-8`}
          >
            <TwGridBox>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={processedDemandData}
                params={searchParam}
                columns={dtColumns}
                dataKey='rowKey'
                emptyMessage={emptyMessage}
                footerColumnGroup={footerGroup}
                scrollHeight='360px'
                selectionMode='multiple'
                selection={checkboxSelection}
                onSelectionChange={e => setCheckboxSelection(e.value)}
                title='청구리스트'
                topBtns={listbtns}
                buttonType={'datatable'}
                selectedRowKey={selectedRow?.rowKey}
                selectedRowClassName='bg-green-100'
                onRowClick={e => handleRowSelected(e.data)}
                onCellEditComplete={handleDemandMemoCellEditComplete}
              />
              {/* ApiDataTable e */}
            </TwGridBox>

            {searchValues.clcdYn === 'CLCD_Y' && (
              <TwGridBox>
                <div className='flex items-end justify-between'>
                  <PageSubTitle>출력옵션</PageSubTitle>
                  <FormBtns
                    btnsList={[
                      {
                        key: 'add',
                        txt: '청구서미리보기',
                        authorities: ['AU_INS'],
                        action: handlePreview,
                      },
                      {
                        key: 'add',
                        txt: '청구서출력',
                        authorities: ['AU_INS'],
                        action: handlePrint,
                      },
                    ]}
                  />
                </div>
                <Form>
                  <FormRow dlClass='grid-cols-[100px_1fr]' rowType='custom'>
                    <FormField label='출력페이지'>
                      {/*<FormSelect*/}
                      {/*  name=''*/}
                      {/*  // value={}*/}
                      {/*  onChange={handleSearchChange}*/}
                      {/*  options={[*/}
                      {/*    { value: '0', label: '표지출력' },*/}
                      {/*    { value: '1', label: '표지미출력' },*/}
                      {/*  ]}*/}
                      {/*  optionLabel='label'*/}
                      {/*  optionValue='value'*/}
                      {/*/>*/}
                      <FormCheckboxGroups
                        inputData={printPageInputData}
                        onChange={handlePrintPageChange}
                        value={printPageValue}
                      />
                    </FormField>
                    {/*<FormField label='정렬'>*/}
                    {/*  <FormSelect*/}
                    {/*    name=''*/}
                    {/*    // value={}*/}
                    {/*    onChange={handleSearchChange}*/}
                    {/*    options={[*/}
                    {/*      { value: '0', label: '수진자별' },*/}
                    {/*      { value: '1', label: '항목별' },*/}
                    {/*    ]}*/}
                    {/*    optionLabel='label'*/}
                    {/*    optionValue='value'*/}
                    {/*  />*/}
                    {/*</FormField>*/}
                    <FormField label='의뢰기간'>
                      <FormSelect
                        name='periodType'
                        // value={}
                        onChange={formik.handleChange}
                        options={[
                          { value: '0', label: '출력안함' },
                          { value: '1', label: '청구기준일(마감일)' },
                          {
                            value: '2',
                            label: '청구기준일(직접입력: 시작일~종료일)',
                          },
                          { value: '3', label: '청구기준월(1일~말일)' },
                          { value: '4', label: '오더등록 마지막 의뢰일' },
                          {
                            value: '5',
                            label: '오더등록 최초의뢰일 ~ 마지막의뢰일',
                          },
                        ]}
                        value={formik.values.periodType}
                        optionLabel='label'
                        optionValue='value'
                      />
                    </FormField>
                    <FormField label='의뢰코드'>
                      <FormSelect
                        name='displyCode'
                        // value={}
                        onChange={formik.handleChange}
                        options={[
                          { value: '0', label: '출력안함' },
                          { value: '1', label: '검사코드' },
                          {
                            value: '2',
                            label: '의보코드',
                          },
                        ]}
                        optionLabel='label'
                        optionValue='value'
                        value={formik.values.displyCode}
                      />
                    </FormField>
                    <FormField label='0원 표시'>
                      <FormSelect
                        name='zeroPriceDisplyYn'
                        // value={}
                        onChange={formik.handleChange}
                        options={[
                          { value: '0', label: '표시함' },
                          { value: '1', label: '표시안함' },
                        ]}
                        optionLabel='label'
                        optionValue='value'
                        value={formik.values.zeroPriceDisplyYn}
                      />
                    </FormField>
                    <FormField label='기준수가'>
                      <FormSelect
                        name='displyCharge'
                        // value={}
                        onChange={formik.handleChange}
                        options={[
                          { value: '0', label: '출력안함' },
                          { value: '1', label: '기준수가출력' },
                          {
                            value: '2',
                            label: '보험수가출력',
                          },
                        ]}
                        optionLabel='label'
                        optionValue='value'
                        value={formik.values.displyCharge}
                      />
                    </FormField>
                    <FormField label='소계합계'>
                      <FormSelect
                        name='subTotalType'
                        // value={}
                        onChange={formik.handleChange}
                        options={[
                          { value: '0', label: '마지막 페이지에만 출력' },
                          { value: '1', label: '모든페이지에 출력' },
                        ]}
                        optionLabel='label'
                        optionValue='value'
                        value={formik.values.subTotalType}
                      />
                    </FormField>
                    <FormField label='안내사항'>
                      <FormTextarea
                        name='information'
                        // value={}
                        onChange={formik.handleChange}
                        rows={5}
                        value={formik.values.information}
                      />
                    </FormField>
                  </FormRow>
                </Form>
              </TwGridBox>
            )}
          </div>

          {/* ApiDataTable s */}
          <ApiDataTable
            dataKey='rowKey'
            api={customerBillService.getRequestList}
            params={requestSearchParam}
            allowApiCall={!!requestSearchParam}
            columns={dtColumns2}
            title='의뢰내역'
            isPaginator
            isHideTotal
            scrollable
            scrollHeight={'480px'}
            onCellEditComplete={handleRequestClosingMemoCellEditComplete}
            topBtns={[
              { key: 'excel', action: () => handleRequestExcelDownload() },
            ]}
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
