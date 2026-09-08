import { TestItemListResponse, TestItemResponse } from '@/core/dto/tst/tstItem.dto';
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormCheckboxGroups,
  FormDate,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
} from '@components/index'
import { useTabTestCode } from '@hooks/tst/tstItem/tstCode/useTabTestCode';
import { TwPgContentInner } from '@utils/tw-list-guide';
import React from 'react';


interface TabTestCodeProps {
  selectedItem: TestItemListResponse | null
  activeIndex: number
}

function TabTestCode({ selectedItem, activeIndex }: TabTestCodeProps) {
  const {
    formik,
    filteredSubItems,
    useYnFilter,
    useYnFilterOptions,
    handleUseYnFilterChange,
    dtColumns,
    gridEmptyMessage,
    selectedSubItem,
    handleRowClick,
    handleNew,
    handleCancel,
    rstTypeOptions,
    rstTypeValue,
    handleRstTypeChange,
    setPeriod,
  } = useTabTestCode({ selectedItem, activeIndex })

  return (
    <TwPgContentInner>
      <Form>
        <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
          <FormField label='검사코드'>
            <FormInput
              className='max-w-[120px]'
              disabled
              value={selectedItem?.tstCd ?? ''}
            />
            <FormInput disabled value={selectedItem?.tstNm ?? ''} />
          </FormField>
          <FormField label='사용여부'>
            <FormRadioGroups
              name='useYnFilter'
              inputData={useYnFilterOptions}
              value={useYnFilter}
              onChange={e => handleUseYnFilterChange(e.value)}
            />
          </FormField>
        </FormRow>
      </Form>
      {/* ApiDataTable s */}
      <ApiDataTable
        apiData={filteredSubItems}
        columns={dtColumns}
        emptyMessage={gridEmptyMessage}
        dataKey='itemSubId'
        selection={selectedSubItem}
        selectionMode='single'
        scrollHeight='350px'
        topBtns={[{ key: 'add', action: handleNew, authorities: ['AU_BOM'] }]}
        isHideTotal
        onRowClick={e => handleRowClick(e.data)}
      />
      {/* ApiDataTable e */}

      <div className='mt-4 space-y-4'>
        <div className='flex justify-end'>
          <FormBtns
            btnsList={[
              {
                key: 'save',
                action: formik.handleSubmit,
                authorities: ['AU_BOM'],
              },
              {
                key: 'del',
                txt: '취소',
                action: handleCancel,
                authorities: ['AU_BOM'],
              },
            ]}
          />
        </div>
        <Form>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField
              error={formik.touched.tstSubCd && formik.errors.tstSubCd}
              label='부속코드'
              required
            >
              <FormInput
                className='max-w-[160px]'
                disabled={!!selectedSubItem}
                name='tstSubCd'
                value={formik.values.tstSubCd}
                onBlur={formik.handleBlur}
                onChange={formik.handleChange}
              />
              <FormCheckboxGroups
                inputData={[{ val: 'useYn', txt: '사용여부' }]}
                value={formik.values.useYn ? ['useYn'] : []}
                onChange={e => {
                  formik.setFieldValue(
                    'useYn',
                    e.value?.includes('useYn') ?? false
                  )
                }}
              />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_30%_20%_30%]' rowType='custom'>
            <FormField
              error={formik.touched.startDt && formik.errors.startDt}
              label='시작일'
              required
            >
              <FormDate
                name='startDt'
                value={
                  formik.values.startDt ? new Date(formik.values.startDt) : null
                }
                onChange={e => setPeriod(e.target)}
              />
            </FormField>
            <FormField
              label='종료일'
              error={formik.touched.endDt && formik.errors.endDt}
            >
              <FormDate
                name='endDt'
                value={
                  formik.values.endDt ? new Date(formik.values.endDt) : null
                }
                onChange={e => setPeriod(e.target)}
              />
            </FormField>
            <FormField
              error={formik.touched.tstSubNm && formik.errors.tstSubNm}
              label='부속코드명'
              required
            >
              <FormInput
                name='tstSubNm'
                value={formik.values.tstSubNm}
                onBlur={formik.handleBlur}
                onChange={formik.handleChange}
              />
            </FormField>
            <FormField
              error={formik.touched.tstSubAbbrNm && formik.errors.tstSubAbbrNm}
              label='약어'
              required
            >
              <FormInput
                name='tstSubAbbrNm'
                value={formik.values.tstSubAbbrNm}
                onBlur={formik.handleBlur}
                onChange={formik.handleChange}
              />
            </FormField>
            <FormField
              error={formik.touched.tstSubEngNm && formik.errors.tstSubEngNm}
              label='부속코드명(영문)'
              required
            >
              <FormInput
                name='tstSubEngNm'
                value={formik.values.tstSubEngNm}
                onBlur={formik.handleBlur}
                onChange={formik.handleChange}
              />
            </FormField>
            <FormField
              error={
                formik.touched.tstSubEngAbbrNm &&
                formik.errors.tstSubEngAbbrNm
              }
              label='약어(영문)'
              required
            >
              <FormInput
                name='tstSubEngAbbrNm'
                value={formik.values.tstSubEngAbbrNm}
                onBlur={formik.handleBlur}
                onChange={formik.handleChange}
              />
            </FormField>
          </FormRow>
          <FormRow dlClass='grid-cols-[20%_80%]' rowType='custom'>
            <FormField label='부속코드명(내부)'>
              <FormInput
                name='tstSubIntNm'
                value={formik.values.tstSubIntNm ?? ''}
                onBlur={formik.handleBlur}
                onChange={e =>
                  formik.setFieldValue('tstSubIntNm', e.target.value || undefined)
                }
              />
            </FormField>
            <FormField label='결과형태'>
              <FormCheckboxGroups
                inputData={rstTypeOptions}
                value={rstTypeValue}
                onChange={handleRstTypeChange}
              />
            </FormField>
          </FormRow>
        </Form>
      </div>
    </TwPgContentInner>
  )
}

export default TabTestCode
