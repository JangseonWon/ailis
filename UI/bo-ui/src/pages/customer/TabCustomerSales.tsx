// ID - CUST_SALES_INFO_REG (final, with selection reset)
import {ApiDataTable, FormBtn, PageFormBtns} from '@/components'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import {
  CustContactRow,
  SalsActionRow,
  SalsPicInfoRow,
  useTabCustomerSales,
} from '@hooks/customer/useTabCustomerSales'
import { TwPgContentInner } from '@utils/tw-list-guide'
import React, { useCallback, useEffect, useMemo, useState } from 'react'
import {useNavigate} from "react-router-dom";

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const {
    isLoading,
    error,
    salsPicInfos,
    salsPicInfosToDelete,
    custContacts,
    custContactsToDelete,
    salsActions,
    salsActionsToDelete,
    handleSaveSalsPicInfos,
    handleSaveCustContacts,
    handleSaveSalsActions,
    handleDeleteSalsPicInfos,
    handleDeleteCustContacts,
    handleDeleteSalsActions,
    salsPicInfoColumns,
    custContactColumns,
    salsActionColumns,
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
        { key: 'add', txt: '+ 추가', authorities: ['AU_CSM'] },
        {
          key: 'del',
          action: () => {
            handleDeleteSalsPicInfos(selectedSalsPicInfos)
            setSelectedSalsPicInfos([])
          },
          authorities: ['AU_CSM'],
        },
        { key: 'save', action: handleSaveSalsPicInfos, authorities: ['AU_CSM'] },
      ] as FormBtn[],
    [
      handleDeleteSalsPicInfos,
      handleSaveSalsPicInfos,
      selectedSalsPicInfos,
    ]
  )

  const custContactTopBtns = useMemo(
    () =>
      [
        { key: 'add', txt: '+ 추가', authorities: ['AU_CSM'] },
        {
          key: 'del',
          action: () => {
            handleDeleteCustContacts(selectedCustContacts)
            setSelectedCustContacts([])
          },
          authorities: ['AU_CSM'],
        },
        { key: 'save', action: handleSaveCustContacts, authorities: ['AU_CSM'] },
      ] as FormBtn[],
    [
      handleDeleteCustContacts,
      handleSaveCustContacts,
      selectedCustContacts,
    ]
  )

  const salsActionTopBtns = useMemo(
    () =>
      [
        { key: 'add', txt: '+ 추가', authorities: ['AU_CSM'] },
        {
          key: 'del',
          action: () => {
            handleDeleteSalsActions(selectedSalsActions)
            setSelectedSalsActions([])
          },
          authorities: ['AU_CSM'],
        },
        { key: 'save', action: handleSaveSalsActions, authorities: ['AU_CSM'] },
      ] as FormBtn[],
    [
      handleDeleteSalsActions,
      handleSaveSalsActions,
      selectedSalsActions,
    ]
  )

  const navigate = useNavigate()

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
          scrollHeight='200px'
          selectionMode='checkbox'
          selection={selectedSalsPicInfos}
          onSelectionChange={onSelectSalsPicInfos}
          title='영업담당자'
          topBtns={salsPicInfoTopBtns}
          buttonType={'datatable'}
          isHideTotal
          scrollable
          loading={isLoading}
          deleteValues={salsPicInfosToDelete}
        />
      </TwPgContentInner>

      <TwPgContentInner>
        {/* 연락처 */}
        <ApiDataTable
          apiData={custContacts}
          columns={custContactColumns}
          dataKey='_uiKey'
          scrollHeight='200px'
          selectionMode='checkbox'
          selection={selectedCustContacts}
          onSelectionChange={onSelectCustContacts}
          title='연락처'
          topBtns={custContactTopBtns}
          buttonType={'datatable'}
          isHideTotal
          scrollable
          loading={isLoading}
          deleteValues={custContactsToDelete}
        />
      </TwPgContentInner>

      <TwPgContentInner>
        {/* 영업활동 */}
        <ApiDataTable
          apiData={salsActions}
          columns={salsActionColumns}
          dataKey='_uiKey'
          scrollHeight='200px'
          selectionMode='checkbox'
          selection={selectedSalsActions}
          onSelectionChange={onSelectSalsActions}
          title='영업활동'
          topBtns={salsActionTopBtns}
          buttonType={'datatable'}
          isHideTotal
          scrollable
          loading={isLoading}
          deleteValues={salsActionsToDelete}
        />
      </TwPgContentInner>
      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            txt: '목록',
            action: () => navigate(`/customer/Customer`),
          },
        ]}
      />
    </div>
  )
}

export default Page
