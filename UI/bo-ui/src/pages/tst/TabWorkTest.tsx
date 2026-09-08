import {
  CodeOption,
  WorkItemFormValue,
  WorkListItemDetailResponse,
  WorkListResponse,
} from '@/core/dto/tst/workList.dto'
import { TestCodeAutoComplete } from '@/core/dto/tst/testResult.dto'
import testCodeMappingService from '@/core/services/customer/testCodeMapping.service'
import workListService from '@/core/services/tst/workList.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormBtns,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormTextarea,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useMemo } from 'react'

interface Props {
  selectedWork: WorkListResponse | null
  selectedItem: WorkListItemDetailResponse | null
  itemForm: WorkItemFormValue
  specimenOptions: CodeOption[]
  tableRefreshKey: number
  onItemSelectionChange: (item: WorkListItemDetailResponse | null) => void
  onItemFormChange: (patch: Partial<WorkItemFormValue>) => void
  onItemSave: () => void
  onItemDelete: () => void
  onItemCancel: () => void
  onStartCreateItem: () => void
}

function Page({
  selectedWork,
  selectedItem,
  itemForm,
  specimenOptions,
  tableRefreshKey,
  onItemSelectionChange,
  onItemFormChange,
  onItemSave,
  onItemDelete,
  onItemCancel,
  onStartCreateItem,
}: Props) {
  const isWorkSelected = Boolean(selectedWork?.wrklistCd)
  const canDeleteItem = Boolean(selectedItem?.wrklistItmId)

  const dtColumns: ColumnProps[] = useMemo(
    () => [
      {
        header: '검사코드',
        field: 'tstCd',
        style: { width: '120px' },
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '검사명',
        field: 'tstNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '검체코드',
        field: 'spcmCd',
        style: { width: '120px' },
      },
      {
        header: '검체명',
        field: 'spcmNm',
        bodyStyle: { textAlign: 'left' },
      },
      {
        header: '검사옵션',
        field: 'tstOption',
        bodyStyle: { textAlign: 'left' },
      },
    ],
    []
  )

  return (
    <TwPgContentInner>
      <Form>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField label='워크코드'>
            <FormInput
              className='max-w-[200px]'
              disabled
              value={selectedWork?.wrklistCd ?? ''}
            />
            <FormInput disabled value={selectedWork?.wrklistNm ?? ''} />
          </FormField>
        </FormRow>
      </Form>

      <ApiDataTable
        key={`work-item-${selectedWork?.wrklistCd ?? 'empty'}-${tableRefreshKey}`}
        api={workListService.getWorkListItems}
        params={selectedWork?.wrklistCd ?? ''}
        allowApiCall={isWorkSelected}
        columns={dtColumns}
        emptyMessage={customEmptyMessageThin()}
        scrollHeight='520px'
        isHideTotal
        dataKey='wrklistItmId'
        selectionMode='single'
        selection={selectedItem}
        onSelectionChange={e =>
          onItemSelectionChange(
            (e.value as WorkListItemDetailResponse | null) ?? null
          )
        }
      />

      <div className='space-y-4'>
        <div className='flex justify-end'>
          <FormBtns
            btnsList={[
              {
                key: 'custom',
                txt: '신규',
                severity: 'secondary',
                action: onStartCreateItem,
                disabled: !isWorkSelected,
              },
              {
                key: 'save',
                action: onItemSave,
                disabled: !isWorkSelected,
              },
              ...(canDeleteItem
                ? [
                    {
                      key: 'del' as const,
                      txt: '삭제',
                      action: onItemDelete,
                      disabled: !isWorkSelected,
                    },
                  ]
                : []),
              {
                key: 'custom',
                txt: '취소',
                severity: 'secondary',
                action: onItemCancel,
              },
            ]}
          />
        </div>

        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='검사코드'>
              <FormAutoInput
                className='max-w-[200px]'
                apiService={testCodeMappingService.getTestCdAutoCompleteList}
                searchParamKey='keyword'
                displayField='tstCd'
                itemTemplate={(item: TestCodeAutoComplete) =>
                  `${item.tstCd} - ${item.tstNm}`
                }
                value={itemForm.tstCd}
                valueExtractor={(displayValue: string) =>
                  displayValue.split(' - ')[0]?.trim() ?? displayValue
                }
                onChange={({ value, selectedItem: selected }) => {
                  const selectedTest = selected as
                    | TestCodeAutoComplete
                    | undefined

                  onItemFormChange({
                    tstCd: value,
                    tstNm: selectedTest?.tstNm ?? '',
                  })
                }}
                disabled={!isWorkSelected}
              />
              <FormInput disabled value={itemForm.tstNm} />
            </FormField>
            <FormField label='검체코드'>
              <FormSelect
                className='max-w-[200px]'
                options={specimenOptions}
                optionLabel='label'
                optionValue='value'
                value={itemForm.spcmCd}
                onChange={e => {
                  const spcmCd = e.value ?? ''
                  const selectedSpecimen = specimenOptions.find(
                    option => option.value === spcmCd
                  )

                  onItemFormChange({
                    spcmCd,
                    spcmNm: selectedSpecimen?.label ?? '',
                  })
                }}
                disabled={!isWorkSelected}
              />
              <FormInput disabled value={itemForm.spcmNm} />
            </FormField>
            <FormField label='옵션'>
              <FormTextarea
                rows={3}
                value={itemForm.tstOption}
                onChange={e =>
                  onItemFormChange({ tstOption: e.target.value ?? '' })
                }
                disabled={!isWorkSelected}
              />
            </FormField>
          </FormRow>
        </Form>
      </div>
    </TwPgContentInner>
  )
}

export default Page
