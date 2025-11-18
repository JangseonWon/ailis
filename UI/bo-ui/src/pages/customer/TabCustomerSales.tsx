// ID - CUST_SALES_INFO_REG (final, with selection reset)
import { ApiDataTable, FormBtn } from '@/components'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import {
  CustContactRow,
  SalsActionRow,
  SalsPicInfoRow,
  useTabCustomerSales,
} from '@hooks/customer/useTabCustomerSales'
import { TwPgContentInner } from '@utils/tw-list-guide'
import React, { useCallback, useEffect, useMemo, useState } from 'react'

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const {
    isLoading,
    error,
    salsPicInfos,
    custContacts,
    salsActions,
    handleSaveSalsPicInfos,
    handleSaveCustContacts,
    handleSaveSalsActions,
    handleDeleteSalsPicInfos,
    handleDeleteCustContacts,
    handleDeleteSalsActions,
    salsPicInfoColumns,
    custContactColumns,
    salsActionColumns,
    handleSalsPicInfoCellEditComplete,
  } = useTabCustomerSales({ customerData })

  // selections
  const [selectedSalsPicInfos, setSelectedSalsPicInfos] = useState<
    SalsPicInfoRow[]
  >([])
  const [selectedCustContacts, setSelectedCustContacts] = useState<
    CustContactRow[]
  >([])
  const [selectedSalsActions, setSelectedSalsActions] = useState<
    SalsActionRow[]
  >([])

  // 데이터 바뀌면 selection 정리 (stale 선택 방지)
  useEffect(() => {
    setSelectedSalsPicInfos([])
  }, [salsPicInfos])
  useEffect(() => {
    setSelectedCustContacts([])
  }, [custContacts])
  useEffect(() => {
    setSelectedSalsActions([])
  }, [salsActions])

  // stable handlers
  const onSelectSalsPicInfos = useCallback((e: any) => {
    setSelectedSalsPicInfos(e.value)
  }, [])
  const onSelectCustContacts = useCallback((e: any) => {
    setSelectedCustContacts(e.value)
  }, [])
  const onSelectSalsActions = useCallback((e: any) => {
    setSelectedSalsActions(e.value)
  }, [])

  // topBtns
  const salsPicInfoTopBtns = useMemo(
    () =>
      [
        { key: 'add', txt: '+ 추가' },
        {
          key: 'del',
          action: () => handleDeleteSalsPicInfos(selectedSalsPicInfos),
        },
        { key: 'save', action: handleSaveSalsPicInfos },
      ] as FormBtn[],
    [handleDeleteSalsPicInfos, handleSaveSalsPicInfos, selectedSalsPicInfos]
  )

  const custContactTopBtns = useMemo(
    () =>
      [
        { key: 'add', txt: '+ 추가' },
        {
          key: 'del',
          action: () => handleDeleteCustContacts(selectedCustContacts),
        },
        { key: 'save', action: handleSaveCustContacts },
      ] as FormBtn[],
    [handleDeleteCustContacts, handleSaveCustContacts, selectedCustContacts]
  )

  const salsActionTopBtns = useMemo(
    () =>
      [
        { key: 'add', txt: '+ 추가' },
        {
          key: 'del',
          action: () => handleDeleteSalsActions(selectedSalsActions),
        },
        { key: 'save', action: handleSaveSalsActions },
      ] as FormBtn[],
    [handleDeleteSalsActions, handleSaveSalsActions, selectedSalsActions]
  )

  return (
    <div className='space-y-8'>
      {error && (
        <div className='rounded-md border border-red-300 bg-red-50 px-3 py-2 text-sm text-red-700'>
          {error}
        </div>
      )}

      <TwPgContentInner>
        {/* 영업담당자 */}
        <ApiDataTable
          apiData={salsPicInfos}
          columns={salsPicInfoColumns}
          dataKey='_uiKey'
          scrollHeight='160px'
          selectionMode='multiple'
          selection={selectedSalsPicInfos}
          onSelectionChange={onSelectSalsPicInfos}
          title='영업담당자'
          topBtns={salsPicInfoTopBtns}
          buttonType={'datatable'}
          isHideTotal
          scrollable
          loading={isLoading}
          onRowEditComplete={handleSalsPicInfoCellEditComplete}
        />
      </TwPgContentInner>

      <TwPgContentInner>
        {/* 연락처 */}
        <ApiDataTable
          apiData={custContacts}
          columns={custContactColumns}
          dataKey='_uiKey'
          scrollHeight='120px'
          selectionMode='multiple'
          selection={selectedCustContacts}
          onSelectionChange={onSelectCustContacts}
          title='연락처'
          topBtns={custContactTopBtns}
          buttonType={'datatable'}
          isHideTotal
          scrollable
          loading={isLoading}
        />
      </TwPgContentInner>

      <TwPgContentInner>
        {/* 영업활동 */}
        <ApiDataTable
          apiData={salsActions}
          columns={salsActionColumns}
          dataKey='_uiKey'
          scrollHeight='120px'
          selectionMode='multiple'
          selection={selectedSalsActions}
          onSelectionChange={onSelectSalsActions}
          title='영업활동'
          topBtns={salsActionTopBtns}
          buttonType={'datatable'}
          isHideTotal
          scrollable
          loading={isLoading}
        />
      </TwPgContentInner>
    </div>
  )
}

export default Page
