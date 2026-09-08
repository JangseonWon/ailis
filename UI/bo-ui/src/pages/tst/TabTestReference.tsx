// ID - TST_ITEM_REF_ITEM_MNG
import { TestItemListResponse, TestItemResponse } from '@/core/dto/tst/tstItem.dto'
import tstItemService from '@/core/services/tst/tstItem.service'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormCheckboxGroups,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
} from '@components/index'
import { useTstItemRef } from '@hooks/tst/tstItem/tstItemRef/useTstItemRef'
import { TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'

interface TabTestReferenceProps {
  selectedItem: TestItemListResponse | null
}

function Page(selectedItem: TabTestReferenceProps) {
  const {
    formikValues,
    dtColumns,
    searchParam,
    refCategoryOptions,
    selectedSpe,
    setSelectedSpe,
    handleSeclectedRow,
    formikHandleChange,
    getSystemCodeName,
    refDisplay,
    saveType,
    handleAddRefItem,
    handleDeleteRefItem,
    submitForm,
    setFieldValue,
    refCdSearchParam,
    setRefCdSearchParams,
    refCdOptions,
    setRefDisplay,
    emptyMessage,
  } = useTstItemRef(selectedItem)

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          api={
            searchParam.tstCd != '' ? tstItemService.getRefItemsByTstCd : null
          }
          columns={dtColumns}
          dataKey='refItemId'
          params={searchParam}
          emptyMessage={emptyMessage}
          scrollHeight='480px'
          selectionMode='single'
          selection={selectedSpe}
          onSelectionChange={e => setSelectedSpe(e.value)}
          onRowClick={handleSeclectedRow}
          topBtns={[
            { key: 'add', action: handleAddRefItem, authorities: ['AU_BOM'] },
            {
              key: 'del',
              action: handleDeleteRefItem,
              authorities: ['AU_BOM'],
            },
          ]}
          isHideTotal
        />
        {/* ApiDataTable e */}

        <div className='flex justify-end'>
          <FormBtns
            btnsList={[
              { key: 'save', action: submitForm, authorities: ['AU_BOM'] },
            ]}
          />
        </div>
        <Form>
          <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
            <FormField label='분류' required>
              <FormSelect
                name='refCateCd'
                value={refCdSearchParam.refCateCd ?? ''}
                options={refCategoryOptions}
                optionLabel='label'
                optionValue='value'
                onChange={e => {
                  setRefCdSearchParams({
                    refCateCd: e.value,
                  })
                  setRefDisplay({
                    refType: '',
                    refSize: '',
                    refCd: '',
                  })
                }}
                disabled={saveType === 'edit'}
              />
            </FormField>
            <FormField label='참조코드' required>
              <FormSelect
                name='refCd'
                value={refDisplay.refCd}
                options={refCdOptions}
                optionLabel='label'
                optionValue='value'
                onChange={e => {
                  const selectedRefCd = e.value
                  const selected = refCdOptions?.find(
                    item => item.value === selectedRefCd
                  )

                  setRefDisplay(prev => ({
                    ...prev,
                    refCd: selectedRefCd,
                    refType: selected?.refType ?? prev.refType,
                    refSize: selected ? String(selected.refSize) : prev.refSize,
                  }))
                }}
                disabled={saveType === 'edit' || !refCdOptions?.length}
              />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
            <FormField label='입력형태'>
              <FormInput
                name='refType'
                value={
                  saveType == 'new'
                    ? getSystemCodeName('TA', refDisplay.refType)
                    : getSystemCodeName('TA', formikValues.refType)
                }
                onChange={formikHandleChange}
                readOnly
              />
            </FormField>
            <FormField label='입력길이'>
              <FormInput
                name='refSize'
                value={
                  saveType == 'new'
                    ? refDisplay.refSize
                    : String(formikValues.refSize ?? '')
                }
                onChange={formikHandleChange}
                readOnly
              />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
            <FormField label='정렬순서'>
              <FormInput
                name='sortOrder'
                value={String(formikValues.sortOrder ?? '')}
                onChange={formikHandleChange}
              />
            </FormField>
            <FormField label='필수여부'>
              <FormCheckboxGroups
                name='estlYn'
                inputData={[{ val: '1', txt: '' }]}
                value={formikValues.estlYn ? ['1'] : []}
                onChange={checkedList => {
                  setFieldValue('estlYn', checkedList.value.includes('1'))
                }}
              />
            </FormField>
          </FormRow>
        </Form>
      </TwPgContentInner>
    </div>
  )
}

export default Page
