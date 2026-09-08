// ID - COMM_CUST_POP
import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRow,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { IconClose } from '@components/shared/icons'
import customerService from '@/core/services/customer/customer.service'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSearchForm } from '@hooks/shared/useSearchForm'
import { TwDivLine, TwDlgBodyInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'
import { Dialog } from 'primereact/dialog'
import React, { useCallback, useMemo, useRef, useState } from 'react'

const initialSearchValues = {
  custCdNm: '',
}

export default function CustomerSearchDlg() {
  const inputRef = useRef<HTMLInputElement>(null)
  const [selectedCustomer, setSelectedCustomer] = useState<any>(null)

  const { isDialogShow, closeDialog, actionTrigger } = useDialog(
    DialogType.CustomerSearchDlg
  )

  const { values, handleChange, submitForm, searchParam, handleReset } =
    useSearchForm(initialSearchValues, () => {})

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      { selectionMode: 'single', style: { width: '36px' } },
      { header: '고객코드', field: 'custCd', style: { width: '150px' } },
      { header: '고객명', field: 'custNm' },
      { header: '영업소', field: 'deptNm', style: { width: '150px' } },
      { header: '고객구분', field: 'custDivCd', style: { width: '120px' } },
      { header: '상태', field: 'custStatCd', style: { width: '100px' } },
    ],
    []
  )

  const handleClose = useCallback(() => {
    closeDialog(() => {
      handleReset()
      setSelectedCustomer(null)
    })
  }, [closeDialog, handleReset])

  const handleApply = useCallback(() => {
    if (selectedCustomer) {
      actionTrigger('onSelect', selectedCustomer)
      handleClose()
    }
  }, [selectedCustomer, actionTrigger, handleClose])

  const handleKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Enter') {
      e.preventDefault()
      submitForm()
    }
  }

  const footerTemplate = (
    <div className='flex w-full justify-center border-t border-gray-200 py-8'>
      <Button
        label='취소'
        outlined
        severity='danger'
        size='large'
        onClick={handleClose}
      />
      <Button label='적용' size='large' onClick={handleApply} />
    </div>
  )

  return (
    <Dialog
      blockScroll
      closeIcon={<IconClose size={24} />}
      draggable={false}
      footer={footerTemplate}
      header='고객조회'
      style={{ width: '60vw' }}
      visible={isDialogShow}
      onHide={handleClose}
      onShow={() => inputRef.current?.focus()}
    >
      <TwDlgBodyInner>
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='고객명/코드'>
              <FormInput
                ref={inputRef}
                name='custCdNm'
                value={values.custCdNm ?? ''}
                onChange={handleChange}
                onKeyDown={handleKeyDown}
              />
            </FormField>
          </FormRow>
        </Form>
        <SearchFormBtns initialize={handleReset} submitForm={submitForm} />
      </TwDlgBodyInner>
      <TwDivLine />
      <TwDlgBodyInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          allowApiCall={!!searchParam}
          api={customerService.getCustList}
          columns={dtColumns}
          dataKey='custMstId'
          emptyMessage={customEmptyMessageThin()}
          isPaginator
          isHideTotal
          params={searchParam}
          scrollHeight='430px'
          selection={selectedCustomer}
          selectionMode='single'
          scrollable
          onSelectionChange={(e: any) => setSelectedCustomer(e.value)}
        />
        {/* ApiDataTable e */}
      </TwDlgBodyInner>
    </Dialog>
  )
}
