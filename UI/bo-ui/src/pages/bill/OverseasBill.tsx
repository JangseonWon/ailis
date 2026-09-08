// ID - CUST_OVERSEA_BILL_REG
import customerService from '@/core/services/customer/customer.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormBtns,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import AuthButton from '@components/shared/button/AuthButton'
import { useOverseasBill } from '@hooks/bill/useOverseasBill'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import {
  TwBtnDivider,
  TwDivLine,
  TwGridBox,
  TwPgContentInner,
} from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { Column } from 'primereact/column'
import { ColumnGroup } from 'primereact/columngroup'
import { ProgressBar } from 'primereact/progressbar'
import { Row } from 'primereact/row'
import React, { useEffect, useMemo } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '해외거래처 청구 관리'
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
    stndDt,
    crcyCd,
    exrtData,
    setExrtData,
    setCheckboxSelection,
    setStndDt,
    setCrcyCd,
    custCdNmDisplay,
    salesOfficeOptions,
    demandTypeOptions,
    crcyOptions,
    searchValues,
    setSearchFieldValue,
    processedDemandData,
    processedRequestData,
    formik,
    custCdNmAutoCompleteHandleChange,
    handleRowSelected,
    handleExrt,
    handleSearchChange,
    handleReset,
    submitSearchForm,
    listbtns,
    btnFlag,
    exrtDataExists,
    displayValue,
    setManualExrt,
    manualExrt,
    handlePrint,
    handleDemandMemoCellEditComplete,
    handleRequestClosingMemoCellEditComplete,
    handleRequestExcelDownload,
    isSalesSlipSyncing,
    salesSlipProgress,
  } = useOverseasBill()

  const demandTotals = useMemo(
    () => ({
      supval: processedDemandData.reduce((s, r) => s + (r.supval ?? 0), 0),
      addtax: processedDemandData.reduce((s, r) => s + (r.addtax ?? 0), 0),
      demandCharge: processedDemandData.reduce(
        (s, r) => s + (r.demandCharge ?? 0),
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
          footer={demandTotals.supval.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column
          footer={demandTotals.addtax.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column
          footer={demandTotals.demandCharge.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column colSpan={8} />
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
                  onChange={e => {
                    handleSearchChange(e)
                    setTimeout(() => submitSearchForm(), 0)
                  }}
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
                isHideTotal
                buttonType={'datatable'}
                selectedRowKey={selectedRow?.rowKey}
                selectedRowClassName='bg-green-100'
                onRowClick={e => handleRowSelected(e.data)}
                onCellEditComplete={handleDemandMemoCellEditComplete}
              />
              {/* ApiDataTable e */}
              {processedDemandData.some(r => !r.demandId) && (
                <p className='mt-1 text-sm text-amber-600'>
                  ※ 해외 거래처의 경우 외화/원화 금액이 혼합 집계되어 있으므로,
                  환율 적용 하여 청구서 생성 후 마감 완료 기준으로 확인
                  부탁드립니다.
                </p>
              )}
            </TwGridBox>

            {searchValues.clcdYn === 'CLCD_Y' && (
              <TwGridBox>
                <div className='flex items-end justify-between'>
                  <PageSubTitle>출력옵션</PageSubTitle>
                  <FormBtns
                    btnsList={[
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
                    <FormField label='의뢰기간'>
                      <FormSelect
                        name='periodType'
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
                  </FormRow>
                </Form>
              </TwGridBox>
            )}
          </div>

          <div className='flex items-end justify-between'>
            <PageSubTitle>의뢰내역</PageSubTitle>
            <div className='flex items-center gap-[8px]'>
              <div className='flex items-center gap-[8px]'>
                <span className='text-gray-700'>환율적용기준일</span>
                <FormDate
                  className='max-w-[130px]'
                  value={stndDt}
                  onChange={e => setStndDt(e.value ?? null)}
                />
              </div>
              <TwBtnDivider />
              <div className='flex items-center gap-[8px]'>
                <span className='text-gray-700'>통화코드</span>
                <FormSelect
                  className='min-w-[130px]'
                  options={crcyOptions}
                  value={processedRequestData[0]?.crcyCd ?? ''}
                  onChange={e => setCrcyCd(e.value)}
                  optionLabel='label'
                  optionValue='value'
                  disabled
                />
                {/*<FormInput*/}
                {/*  className='min-w-[130px]'*/}
                {/*  disabled*/}
                {/*  value={processedRequestData[0]?.crcyCd ?? ''}*/}
                {/*/>*/}
              </div>
              <TwBtnDivider />
              <div className='flex items-center gap-[8px]'>
                <span className='text-gray-700'>환율</span>
                <FormInput
                  className='max-w-[130px]'
                  value={
                    // exrtData[0]?.stndExrt.toString() ?? '환율 정보가 없습니다.'
                    displayValue
                  }
                  name={'exrtData'}
                  readOnly={exrtDataExists}
                  onChange={e => {
                    setManualExrt(e.target.value)
                  }}
                  onFocus={() => {
                    if (!manualExrt) setManualExrt('')
                  }}
                  placeholder={'환율 정보가 없습니다.'}
                />
              </div>
              <TwBtnDivider />
              <AuthButton
                severity='danger'
                outlined
                onClick={() => handleExrt()}
                disabled={btnFlag}
                authorities={['AU_INM']}
              >
                환율적용
              </AuthButton>
            </div>
          </div>
          {/* ApiDataTable s */}
          <ApiDataTable
            dataKey='rowKey'
            apiData={processedRequestData}
            columns={dtColumns2}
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
