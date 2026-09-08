import {
  CollectionBillResponse,
  bankDepositResponse,
  cardPaymentResponse,
} from '@/core/dto/bill/collection.dto'
import { collectionService } from '@/core/services/bill/collection.service'
import customerService from '@/core/services/customer/customer.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormBtns,
  FormDate,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { useCustomerTransaction } from '@hooks/bill/customerTransaction/useCustomerTransaction'
import { tempDtData } from '@pages/temp/temp.constants'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { formatKrwAmount } from '@utils/shared/common.utils'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Column, ColumnProps } from 'primereact/column'
import { ColumnGroup } from 'primereact/columngroup'
import { Dialog } from 'primereact/dialog'
import { ProgressBar } from 'primereact/progressbar'
import { Row } from 'primereact/row'
import React, { useCallback, useEffect, useMemo } from 'react'
import { useLocation } from 'react-router-dom'

const toYmd = (d: Date) =>
  `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`

function Page() {
  const pageTitle = '거래처 입출금 관리'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const {
    // 검색
    searchForm,
    mergedSearchParam,
    handleSearch,
    handleResetSearch,
    // form 사용
    formik,
    closingOptions,
    // 자동완성 관련
    directAcctDisplay,
    custCdSelect,
    custNm,
    // 옵션
    salesOfficeOptions,
    payMethodCdOption,
    cardBankOptions,
    // 핸들러
    handleAcctAutoComp,
    handleOpenCardHistoryDlg,
    handleOpenBankHistoryDlg,
    handleSelectChange,
    handleCustCdAutoSelect,
    handleCardBankSelect,
    handleLedgerExcelDownload,
    // api 데이터
    ledger,
    transactions,
    selectedColBill,
    setSelectedColBill,
    checkboxSelection,
    setCheckBoxSelection,
    cardModalData,
    // 컬럼
    dtColumns,
    dtColumns2,
    //버튼
    btnsList,
    tableBtnList,
    // 드릴다운 분배 조회 모달
    detailModalVisible,
    setDetailModalVisible,
    detailModalData,
    detailModalLoading,
    detailModalMeta,
    handleOpenDetailModal,
    bankInfoMap,
    ledgerStartDt,
    setLedgerStartDt,
    ledgerEndDt,
    setLedgerEndDt,
    isErpSending,
    erpSendProgress,
  } = useCustomerTransaction()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname, pageTitle])

  const filteredDemandTotal = useMemo(
    () => (transactions ?? []).reduce((s, t) => s + (t.demandAmt ?? 0), 0),
    [transactions]
  )
  const filteredCollectTotal = useMemo(
    () => (transactions ?? []).reduce((s, t) => s + (t.collectAmt ?? 0), 0),
    [transactions]
  )

  const handlePayAmtChange = useCallback(
    (e: React.ChangeEvent<HTMLInputElement>) => {
      const raw = e.target.value.replace(/,/g, '')
      formik.setFieldValue('payAmt', raw === '' ? '' : Number(raw))
    },
    [formik]
  )

  const payCurrencyCd = useMemo(() => {
    if (!formik.values.payMethodCd) return ''
    if (formik.values.payMethodCd !== 'PMMT_DP') return 'KRW'

    const selectedOption = cardBankOptions.find(
      option => option.value === formik.values.cardCompCd
    )
    return selectedOption?.currencyCd || 'KRW'
  }, [formik.values.payMethodCd, formik.values.cardCompCd, cardBankOptions])

  // 입금목록 컬럼 + 분배확인 버튼
  const dtColumns2WithDetail = useMemo<ColumnProps[]>(
    () => [
      ...dtColumns2,
      {
        header: '세부내역',
        field: 'colbillId',
        style: { width: '90px', textAlign: 'center' },
        body: (rowData: CollectionBillResponse) => (
          <div className='flex justify-center'>
            <Button
              icon='pi pi-search'
              severity='info'
              text
              size='small'
              type='button'
              onClick={e => {
                e.stopPropagation()
                handleOpenDetailModal(rowData)
              }}
            />
          </div>
        ),
      },
    ],
    [dtColumns2, handleOpenDetailModal]
  )

  const footerGroup = (
    <ColumnGroup>
      <Row>
        <Column colSpan={6} />
        <Column
          footer={filteredDemandTotal.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column
          footer={filteredCollectTotal.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column colSpan={2} />
      </Row>
    </ColumnGroup>
  )

  return (
    <>
      {isErpSending && (
        <div className='fixed inset-0 z-[999] flex items-center justify-center bg-black/40'>
          <div className='flex w-[520px] flex-col gap-4 rounded-xl bg-white p-8 shadow-xl'>
            <p className='text-center text-sm leading-relaxed text-gray-700'>
              ERP 전송 중입니다. 잠시만 기다려 주세요.
            </p>
            {erpSendProgress.total > 0 ? (
              <>
                <ProgressBar
                  value={Math.round(
                    (erpSendProgress.current / erpSendProgress.total) * 100
                  )}
                />
                <p className='text-center text-xs text-gray-500'>
                  {erpSendProgress.current} / {erpSendProgress.total}건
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
              <FormField label='마감구분'>
                <FormSelect
                  name={'closingCd'}
                  options={closingOptions}
                  optionLabel={'label'}
                  optionValue={'value'}
                  value={searchForm.values.closingCd}
                  onChange={searchForm.handleChange}
                />
              </FormField>
              <FormField label='입금일'>
                <FormDate
                  name={'startDt'}
                  value={
                    searchForm.values.startDt
                      ? new Date(searchForm.values.startDt)
                      : new Date(
                          new Date().getFullYear(),
                          new Date().getMonth(),
                          1
                        )
                  }
                  onChange={searchForm.handleChange}
                />
                ~
                <FormDate
                  name={'endDt'}
                  value={
                    searchForm.values.endDt
                      ? new Date(searchForm.values.endDt)
                      : new Date()
                  }
                  onChange={searchForm.handleChange}
                />
              </FormField>
              <FormField label='고객코드'>
                <FormAutoInput
                  name='custCd'
                  value={directAcctDisplay}
                  onChange={handleAcctAutoComp}
                  apiService={customerService.getCustCdNmAutoCompleteList}
                  searchParamKey='custCdNm'
                  displayField='custNm'
                  additionalParams={{ custStatCds: ['CSST_N', 'CSST_RS'] }}
                  itemTemplate={item => `${item.custCd}-${item.custNm}`}
                  placeholder='고객코드 또는 고객명 입력'
                />
              </FormField>
              <FormField label='영업소'>
                <FormSelect
                  name={'bzoffiCd'}
                  options={salesOfficeOptions}
                  optionLabel={'label'}
                  optionValue={'value'}
                  value={searchForm.values.bzoffiCd}
                  onChange={searchForm.handleChange}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            submitForm={handleSearch}
            initialize={handleResetSearch}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[45%_1fr] gap-6'>
            <TwGridBox>
              <div className='flex items-end justify-between'>
                <PageSubTitle>입금등록</PageSubTitle>
                <FormBtns btnsList={btnsList} />
              </div>
              <Form>
                <FormRow
                  dlClass='grid-cols-[100px_1fr_100px_1fr]'
                  rowType='custom'
                >
                  <FormField label='고객코드'>
                    <FormAutoInput
                      className='max-w-[180px]'
                      name={'custCd'}
                      apiService={customerService.getCustCdNmAutoCompleteList}
                      searchParamKey='custCdNm'
                      displayField='custNm'
                      additionalParams={{
                        custStatCds: ['CSST_N', 'CSST_RS'],
                      }}
                      itemTemplate={item => `${item.custCd}-${item.custNm}`}
                      value={custCdSelect ?? selectedColBill?.custCd}
                      onChange={handleCustCdAutoSelect}
                      placeholder='고객코드 또는 고객명 입력'
                    />
                    <FormInput value={custNm} disabled />
                  </FormField>
                  <FormField label='입금구분'>
                    <FormSelect
                      className='max-w-[130px]'
                      options={payMethodCdOption}
                      optionLabel={'label'}
                      optionValue={'value'}
                      value={formik.values.payMethodCd ?? ''}
                      onChange={handleSelectChange('payMethodCd')}
                      name={'payMethodCd'}
                    />
                    <FormSelect
                      options={cardBankOptions}
                      name={'cardCompNm'}
                      optionLabel={'label'}
                      optionValue={'value'}
                      value={formik.values.cardCompCd ?? ''}
                      onChange={handleCardBankSelect}
                      disabled={
                        !formik.values.payMethodCd ||
                        cardBankOptions.length === 0
                      }
                    />
                  </FormField>
                  <FormField label='입출금일자'>
                    <FormDate
                      name={'colbillDt'}
                      value={
                        formik.values.colbillDt
                          ? new Date(formik.values.colbillDt)
                          : new Date()
                      }
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  {/*<FormField label='입금자명'>*/}
                  {/*  <FormInput />*/}
                  {/*</FormField>*/}
                  <FormField label='입금금액'>
                    <div className='grid w-full grid-cols-[1fr_90px] gap-2'>
                      <FormInput
                        name={'payAmt'}
                        inputMode='numeric'
                        value={formatKrwAmount(formik.values.payAmt)}
                        onChange={handlePayAmtChange}
                        onBlur={formik.handleBlur}
                      />
                      <FormInput
                        value={payCurrencyCd}
                        disabled
                        style={{ textAlign: 'center' }}
                      />
                    </div>
                  </FormField>
                  <FormField label='선수금여부'>
                    <FormRadioGroups
                      inputData={[
                        { val: false, txt: '선수금아님' },
                        { val: true, txt: '선수금' },
                      ]}
                      // onChange={handleSelectChange('advreceYn')}
                      onChange={formik.handleChange}
                      name='advreceYn'
                      value={formik.values.advreceYn}
                      onBlur={formik.handleBlur}
                    />
                  </FormField>
                  <FormField label='입금ID'>
                    <FormInput
                      disabled
                      name={'colbillId'}
                      value={selectedColBill?.colbillId ?? ''}
                    />
                  </FormField>
                  <FormField label='회계번호'>
                    <FormInput
                      disabled
                      value={selectedColBill?.salesSlstmtNo ?? ''}
                    />
                  </FormField>
                </FormRow>
                <FormRow dlClass='grid-cols-[100px_1fr]' rowType='custom'>
                  <FormField label='비고'>
                    <FormInput
                      onChange={formik.handleChange}
                      value={formik.values.remark ?? ''}
                      name={'remark'}
                      onBlur={formik.handleBlur}
                    />
                  </FormField>
                </FormRow>
              </Form>

              <div className='grid grid-cols-2'>
                <div className='space-y-4'>
                  <PageSubTitle>카드수금정보</PageSubTitle>
                  <Form>
                    <FormRow dlClass='grid-cols-[100px_1fr]' rowType='custom'>
                      <FormField label='카드수금ID'>
                        <FormInput
                          disabled
                          value={formik.values.cardPayId ?? ''}
                          name={'cardPayId'}
                          onChange={formik.handleChange}
                        />
                        <Button
                          severity='info'
                          type='button'
                          outlined
                          onClick={handleOpenCardHistoryDlg}
                          disabled={formik.values.payMethodCd != 'PMMT_CD'}
                        >
                          선택
                        </Button>
                      </FormField>
                    </FormRow>
                    <FormRow
                      dlClass='grid-cols-[100px_1fr_100px_1fr]'
                      rowType='custom'
                    >
                      <FormField label='승인번호'>
                        <FormInput
                          disabled
                          value={formik.values.cardApprNo ?? ''}
                          onChange={formik.handleChange}
                          name={'cardApprNo'}
                          onBlur={formik.handleBlur}
                        />
                      </FormField>
                      <FormField label='카드번호'>
                        <FormInput
                          disabled
                          value={formik.values.cardNo ?? ''}
                          onChange={formik.handleChange}
                          onBlur={formik.handleBlur}
                        />
                      </FormField>
                      <FormField label='할부개월'>
                        <FormInput
                          disabled
                          value={
                            cardModalData?.instlMonth ??
                            selectedColBill?.instlMonth ??
                            ''
                          }
                          onBlur={formik.handleBlur}
                          onChange={formik.handleChange}
                        />
                      </FormField>
                      <FormField label='거래구분'>
                        <FormInput
                          disabled
                          value={
                            cardModalData?.payDivCd ??
                            selectedColBill?.payDivCd ??
                            ''
                          }
                        />
                      </FormField>
                    </FormRow>
                    <FormRow dlClass='grid-cols-[100px_1fr]' rowType='custom'>
                      <FormField label='주문번호'>
                        <FormInput
                          name={'cardBillNo'}
                          disabled
                          value={formik.values.cardBillNo ?? ''}
                          onChange={formik.handleChange}
                        />
                      </FormField>
                    </FormRow>
                  </Form>
                </div>
                <div className='space-y-4'>
                  <PageSubTitle>통장수금정보</PageSubTitle>
                  <Form>
                    <FormRow dlClass='grid-cols-[100px_1fr]' rowType='custom'>
                      <FormField label='통장수금ID'>
                        <FormInput
                          disabled
                          name={'bankDepositId'}
                          value={formik.values.bankDepositId ?? ''}
                        />
                        <Button
                          severity='info'
                          type='button'
                          outlined
                          onClick={handleOpenBankHistoryDlg}
                          disabled={formik.values.payMethodCd != 'PMMT_DP'}
                        >
                          선택
                        </Button>
                      </FormField>
                      <FormField label='회계연도'>
                        <FormInput
                          disabled
                          value={formik.values.accountYear ?? ''}
                        />
                      </FormField>
                      <FormField label='가수금전표'>
                        <FormInput
                          disabled
                          value={formik.values.surecpSlstmtNo ?? ''}
                          onChange={formik.handleChange}
                        />
                      </FormField>
                    </FormRow>
                  </Form>
                </div>
              </div>
            </TwGridBox>

            <TwGridBox>
              <div className='flex items-end justify-between'>
                <PageSubTitle>거래내역</PageSubTitle>
                <div className='flex items-center gap-[8px]'>
                  <FormDate
                    name='ledgerStartDt'
                    value={ledgerStartDt}
                    onChange={e => {
                      if (e.target.value instanceof Date)
                        setLedgerStartDt(e.target.value)
                    }}
                  />
                  ~
                  <FormDate
                    name='ledgerEndDt'
                    value={ledgerEndDt}
                    onChange={e => {
                      if (e.target.value instanceof Date)
                        setLedgerEndDt(e.target.value)
                    }}
                  />
                  <FormBtns
                    btnsList={[
                      {
                        key: 'excel',
                        action: () =>
                          handleLedgerExcelDownload(
                            toYmd(ledgerStartDt),
                            toYmd(ledgerEndDt)
                          ),
                        disabled: !transactions || transactions.length === 0,
                        authorities: ['AU_PYS'],
                      },
                    ]}
                  />
                </div>
              </div>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={transactions}
                columns={dtColumns}
                footerColumnGroup={footerGroup}
                scrollHeight='385px'
                isHideTotal
                dataKey={'uniqueKey'}
              />
              {/* ApiDataTable e */}
            </TwGridBox>
          </div>

          {/* ApiDataTable s */}
          <ApiDataTable
            topBtns={tableBtnList}
            api={collectionService.getCollectionBills}
            columns={dtColumns2WithDetail}
            title='입금목록'
            isHideTotal
            params={mergedSearchParam}
            dataKey={'colbillId'}
            scrollHeight={'480px'}
            selectionMode={'multiple'}
            scrollable
            selection={checkboxSelection}
            onSelectionChange={e => setCheckBoxSelection(e.value)}
            selectedRowKey={selectedColBill?.colbillId}
            selectedRowClassName={'bg-green-100'}
            onRowClick={e => {
              setSelectedColBill(e.data)
            }}
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>

      {/* 수금 세부내역 드릴다운 모달 */}
      <Dialog
        header='수금 세부내역'
        visible={detailModalVisible}
        style={{ width: '1160px', maxWidth: '95vw' }}
        onHide={() => setDetailModalVisible(false)}
      >
        {detailModalMeta && (
          <div className='mb-4 rounded bg-gray-50 px-4 py-3 text-base text-gray-600'>
            <span className='mr-6'>
              <span className='font-semibold'>입금구분: </span>
              {detailModalMeta.payMethodNm || detailModalMeta.payMethodCd}
            </span>
            {detailModalMeta.payMethodCd === 'PMMT_CD' ? (
              <>
                <span className='mr-6'>
                  <span className='font-semibold'>카드명: </span>
                  {detailModalMeta.cardCompNm || '-'}
                </span>
                <span className='mr-6'>
                  <span className='font-semibold'>카드번호: </span>
                  {detailModalMeta.cardNo || '-'}
                </span>
              </>
            ) : detailModalMeta.payMethodCd === 'PMMT_DP' ? (
              <>
                <span className='mr-6'>
                  <span className='font-semibold'>은행명: </span>
                  {detailModalMeta.cardCompNm ||
                    bankInfoMap[detailModalMeta.accountNo] ||
                    '-'}
                </span>
                <span className='mr-6'>
                  <span className='font-semibold'>계좌번호: </span>
                  {detailModalMeta.accountNo || '-'}
                </span>
              </>
            ) : null}
            {(detailModalMeta.detailCnt ?? 0) > 1 && (
              <span className='font-semibold text-blue-600'>
                통합발행 ({detailModalMeta.detailCnt}개 거래처)
              </span>
            )}
          </div>
        )}
        {detailModalLoading ? (
          <div className='py-8 text-center text-lg text-gray-500'>
            로딩 중...
          </div>
        ) : detailModalData.length === 0 ? (
          <div className='py-8 text-center text-lg text-gray-400'>
            세부 내역이 없습니다.
          </div>
        ) : (
          <table className='w-full border-collapse text-lg'>
            <thead>
              <tr className='bg-gray-50'>
                <th className='border px-4 py-3 text-left'>대표/부속</th>
                <th className='border px-4 py-3 text-left'>고객코드</th>
                <th className='border px-4 py-3 text-left'>고객명</th>
                <th className='border px-4 py-3 text-right'>금액</th>
                <th className='border px-4 py-3 text-left'>비고</th>
              </tr>
            </thead>
            <tbody>
              {detailModalData.map(d => (
                <tr key={d.colbillDetailId}>
                  <td className='border px-4 py-3'>
                    <span
                      className={
                        d.isRprs
                          ? 'font-semibold text-blue-700'
                          : 'text-gray-500'
                      }
                    >
                      {d.isRprs ? '대표' : '부속'}
                    </span>
                  </td>
                  <td className='border px-4 py-3'>{d.custCd}</td>
                  <td className='border px-4 py-3'>{d.custNm ?? '-'}</td>
                  <td className='border px-4 py-3 text-right'>
                    {Number(d.payAmt).toLocaleString()}
                  </td>
                  <td className='border px-4 py-3'>{d.remark ?? ''}</td>
                </tr>
              ))}
            </tbody>
            <tfoot>
              <tr className='bg-gray-50 font-semibold'>
                <td className='border px-4 py-3' colSpan={3}>
                  합계
                </td>
                <td className='border px-4 py-3 text-right'>
                  {detailModalData
                    .reduce((s, d) => s + Number(d.payAmt), 0)
                    .toLocaleString()}
                </td>
                <td className='border px-4 py-3' />
              </tr>
            </tfoot>
          </table>
        )}
      </Dialog>
    </>
  )
}

export default Page
