import customerService from '@/core/services/customer/customer.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormRow,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import { useChargeRecalcDlg } from '@hooks/bill/useChargeRecalcDlg'
import useDialog from '@hooks/shared/useDialog'
import { TwDlgBodyInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import { BlockUI } from 'primereact/blockui'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Toast } from 'primereact/toast'
import React, { useCallback, useEffect, useRef, useState } from 'react'

export default function ChargeRecalcDlg() {
  const { isDialogShow, closeDialog, actionTrigger, dialogData } = useDialog(
    DialogType.ChargeRecalcDlg
  )
  const toast = useRef<Toast>(null)

  const {
    selectedRows,
    setSelectedRows,
    isLoading,
    isUpdating,
    searchParams,
    handleSearchParamChange,
    handleSearch,
    handleUpdate,
    resetState,
    dtColumns,
    totals,
    tempDtData,
  } = useChargeRecalcDlg({
    isDialogShow,
    closeDialog,
    actionTrigger,
    toast,
  })

  // 부모에서 전달받은 기간 자동 세팅
  useEffect(() => {
    if (isDialogShow && dialogData) {
      const data = dialogData as { startDt?: string; endDt?: string }
      if (data.startDt) handleSearchParamChange('startDt', data.startDt)
      if (data.endDt) handleSearchParamChange('endDt', data.endDt)
    }
  }, [isDialogShow, dialogData])

  // 거래처 자동완성
  const [custCdNmDisplay, setCustCdNmDisplay] = useState('')

  const custCdNmAutoCompleteHandleChange = useCallback(
    (e: any) => {
      if (typeof e === 'object' && e?.custCd) {
        handleSearchParamChange('custCd', e.custCd)
        setCustCdNmDisplay(`${e.custCd} - ${e.custNm}`)
      } else {
        handleSearchParamChange('custCd', '')
        setCustCdNmDisplay(typeof e === 'string' ? e : '')
      }
    },
    [handleSearchParamChange]
  )

  useEffect(() => {
    if (!isDialogShow) {
      setCustCdNmDisplay('')
    }
  }, [isDialogShow])

  const formatCurrency = (value: number) => value.toLocaleString('ko-KR')

  const headerTemplate = '수가 재계산'

  const footerTemplate = (
    <div className='flex w-full items-center justify-between border-t border-gray-200 px-4 py-8'>
      <div className='text-sm text-gray-500'>
        {totals.count > 0 && (
          <span>
            총 <strong>{totals.count}</strong>건 / 차액 합계:{' '}
            <strong
              className={
                totals.diffTotal > 0 ? 'text-red-500' : 'text-blue-500'
              }
            >
              {totals.diffTotal > 0 ? '+' : ''}
              {formatCurrency(totals.diffTotal)}
            </strong>
          </span>
        )}
      </div>
      <div className='flex gap-2'>
        <Button
          label='닫기'
          outlined
          severity='secondary'
          onClick={() => {
            resetState()
            closeDialog()
          }}
        />
        <Button
          disabled={selectedRows.length === 0 || isUpdating}
          label={
            isUpdating ? '갱신 중...' : `선택건 갱신 (${selectedRows.length}건)`
          }
          loading={isUpdating}
          onClick={handleUpdate}
        />
      </div>
    </div>
  )

  const blockTemplate = (
    <div className='flex flex-col items-center justify-center'>
      <ProgressSpinner
        strokeWidth='4'
        style={{ width: '50px', height: '50px' }}
      />
      <div className='text-white-700 mt-4 text-lg font-semibold'>
        {isLoading ? '조회 중입니다...' : '갱신 중입니다...'}
      </div>
    </div>
  )

  return (
    <>
      <Toast ref={toast} />
      <Dialog
        blockScroll
        closeIcon={<IconClose size={24} />}
        draggable={false}
        footer={footerTemplate}
        header={headerTemplate}
        style={{ width: '85vw', maxWidth: '1200px' }}
        visible={isDialogShow}
        onHide={() => {
          resetState()
          closeDialog()
        }}
      >
        <BlockUI blocked={isLoading || isUpdating} template={blockTemplate}>
          <TwDlgBodyInner>
            <Form>
              <FormRow rowType='quarter'>
                <FormField label='시작일'>
                  <FormDate
                    name='startDt'
                    value={
                      searchParams.startDt
                        ? dayjs(searchParams.startDt).toDate()
                        : null
                    }
                    onChange={e =>
                      handleSearchParamChange(
                        'startDt',
                        e.value
                          ? dayjs(e.value as Date).format('YYYY-MM-DD')
                          : ''
                      )
                    }
                  />
                </FormField>
                <FormField label='종료일'>
                  <FormDate
                    name='endDt'
                    value={
                      searchParams.endDt
                        ? dayjs(searchParams.endDt).toDate()
                        : null
                    }
                    onChange={e =>
                      handleSearchParamChange(
                        'endDt',
                        e.value
                          ? dayjs(e.value as Date).format('YYYY-MM-DD')
                          : ''
                      )
                    }
                  />
                </FormField>
                <FormField label='거래처'>
                  <FormAutoInput
                    name='custCdNm'
                    value={custCdNmDisplay}
                    onChange={custCdNmAutoCompleteHandleChange}
                    apiService={customerService.getCustCdNmAutoCompleteList}
                    searchParamKey='custCdNm'
                    displayField='custNm'
                    itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                    placeholder='거래처 코드 또는 명 입력'
                  />
                </FormField>
                <FormField label=''>
                  <Button
                    disabled={isLoading}
                    label='조회'
                    loading={isLoading}
                    severity='info'
                    type='button'
                    onClick={handleSearch}
                  />
                </FormField>
              </FormRow>
            </Form>

            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns}
              dataKey='tstItemId'
              emptyMessage={customEmptyMessageThin()}
              isHideTotal
              scrollHeight='400px'
              selection={selectedRows}
              selectionMode='checkbox'
              onSelectionChange={(e: any) => setSelectedRows(e.value)}
              scrollable
            />
          </TwDlgBodyInner>
        </BlockUI>
      </Dialog>
    </>
  )
}
