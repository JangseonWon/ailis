import { collectionService } from '@/core/services/bill/collection.service'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormRow,
  FormSelect,
  SearchFormBtns,
} from '@components/index'
import { IconClose } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import { useCardHistoryDlg } from '@hooks/bill/customerTransaction/useCardHistoryDlg'
import useDialog from '@hooks/shared/useDialog'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import React, { useMemo } from 'react'

export default function CardHistoryDlg() {
  const { isDialogShow, closeDialog, dialogKind, dialogData, actionTrigger } =
    useDialog(DialogType.CardHistoryDlg)

  const initialSelectedTrans = dialogData?.initialSelected ?? null

  const {
    transColumns,
    colbillColumns,
    emptyMessage,
    searchForm,
    handleSearch,
    handleReset,
    selectedTrans,
    handleSelectionChange,
    regYnOption,
    mergedSearchParam,
    handleRegi,
  } = useCardHistoryDlg(initialSelectedTrans)

  const colbillParams = useMemo(
    () =>
      selectedTrans?.cardPayId
        ? { cardPayId: selectedTrans.cardPayId }
        : null,
    [selectedTrans]
  )

  const headerTemplate = '신용카드 입금내역 조회'

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='닫기'
        severity='danger'
        size='large'
        outlined
        onClick={() => {
          if (!initialSelectedTrans) {
            handleReset()
          }
          closeDialog()
        }}
      />
    </div>
  )

  return (
    <Dialog
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header={headerTemplate}
      style={{ width: '80vw' }}
      visible={isDialogShow}
      blockScroll
      onHide={() => {
        handleReset()
        closeDialog()
      }}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
            <FormField label='기간'>
              <FormDate
                name='startDt'
                value={
                  searchForm.values.startDt
                    ? new Date(searchForm.values.startDt)
                    : null
                }
                onChange={e => searchForm.setFieldValue('startDt', e.value)}
              />
              ~
              <FormDate
                name='endDt'
                value={
                  searchForm.values.endDt
                    ? new Date(searchForm.values.endDt)
                    : null
                }
                onChange={e => searchForm.setFieldValue('endDt', e.value)}
              />
            </FormField>
            <FormField label='등록여부'>
              <FormSelect
                name='regYn'
                value={searchForm.values.regYn}
                options={regYnOption}
                optionLabel='label'
                optionValue='value'
                defaultValue='false'
                onChange={searchForm.handleChange}
              />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns initialize={handleReset} submitForm={handleSearch} />
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          api={collectionService.getCardPayments}
          params={mergedSearchParam}
          columns={transColumns}
          emptyMessage={emptyMessage}
          isHideTotal
          scrollHeight='300px'
          dataKey='cardApprNo'
          selection={selectedTrans}
          selectionMode='single'
          onSelectionChange={handleSelectionChange}
          topBtns={[{ key: 'add', txt: '신규등록', action: handleRegi }]}
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        {/* 선택 행으로 생성된 수금(colbill) s */}
        {!colbillParams ? (
          <div className='flex h-[200px] items-center justify-center rounded border border-dashed border-gray-300 text-gray-400'>
            위 목록에서 입금내역을 선택하세요.
          </div>
        ) : (
          <ApiDataTable
            api={collectionService.getColbillsByCardPay}
            params={colbillParams}
            columns={colbillColumns}
            emptyMessage={emptyMessage}
            isHideTotal
            scrollHeight='200px'
            dataKey='colbillId'
          />
        )}
        {/* 선택 행으로 생성된 수금(colbill) e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
