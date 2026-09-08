// ID - TST_ITEM_CHARGE_MNG
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormDate,
  FormField,
  FormInput,
  FormRow,
} from '@/components'
import { TestItemListResponse, TestItemResponse } from '@/core/dto/tst/tstItem.dto'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import FormNumberInput from '@components/shared/form/FormNumberInput'
import { useTabTestCharge } from '@hooks/tst/tstItem/tstCharge/useTabTestCharge'
import { TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useCallback } from 'react'

interface TabTestBasicProps {
  selectedItem: TestItemListResponse | null
  activeIndex: number
}

function Page({ selectedItem, activeIndex }: TabTestBasicProps) {
  const {
    dtColumns,
    apiParams,
    formik,
    submitForm,
    apiData,
    selectedRow,
    setSelectedRow,
    saveType,
    handleSelectedRow,
    handleRegister,
  } = useTabTestCharge({ selectedItem, activeIndex })

  const emptyMessage = useCallback(() => customEmptyMessageThin(), [])

  return (
    <TwPgContentInner>
      <div className='grid grid-cols-[1fr_45%] gap-8'>
        <TwGridBox>
          {/* ApiDataTable s */}
          <ApiDataTable
            apiData={apiData}
            columns={dtColumns}
            dataKey='stndChargeId'
            emptyMessage={emptyMessage}
            selectionMode='single'
            selection={selectedRow}
            onSelectionChange={e => setSelectedRow(e.value)}
            onRowClick={handleSelectedRow}
            isHideTotal
          />
          {/* ApiDataTable e */}
        </TwGridBox>
        <TwGridBox>
          <div className='flex justify-end'>
            <FormBtns
              btnsList={[
                { key: 'add', action: handleRegister, authorities: ['AU_BOM'] },
                { key: 'save', action: submitForm, authorities: ['AU_BOM'] },
              ]}
            />
          </div>
          <Form>
            <FormRow dlClass='grid-cols-[30%_70%]' rowType='custom'>
              <FormField
                label='수가 시작일'
                error={!formik.values.applyStartDt}
                required
              >
                <FormDate
                  name='applyStartDt'
                  value={formik.values.applyStartDt}
                  onChange={e => formik.setFieldValue('applyStartDt', e.value)}
                  onBlur={formik.handleBlur}
                  readOnlyInput={saveType === 'edit'}
                />
              </FormField>
              <FormField
                label='수가 종료일'
                error={!formik.values.applyEndDt}
                required
              >
                <FormDate
                  name='applyEndDt'
                  value={formik.values.applyEndDt}
                  onChange={e => formik.setFieldValue('applyEndDt', e.value)}
                  onBlur={formik.handleBlur}
                  readOnlyInput={saveType === 'edit'}
                />
              </FormField>
              <FormField label='보험코드'>
                <FormInput
                  name='insuCd'
                  value={formik.values.insuCd}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField label='출력 보험코드'>
                <FormInput
                  name='outputInsuCd'
                  value={formik.values.outputInsuCd}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField label='보험분류'>
                <FormInput
                  name='insuCateNo'
                  value={formik.values.insuCateNo}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField label='질가산코드'>
                <FormInput
                  name='qladCd'
                  value={formik.values.qladCd}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField label='상대가치점수'>
                <FormNumberInput
                  name='relatValuePoint'
                  tooltipText='숫자만 입력하세요.'
                  value={String(formik.values.relatValuePoint)}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField
                label='공급액'
                error={formik.touched.supval && formik.errors.supval}
                required
              >
                <FormNumberInput
                  name='supval'
                  tooltipText='숫자만 입력하세요.'
                  value={String(formik.values.supval)}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField
                label='보험수가'
                error={formik.touched.insurePrice && formik.errors.insurePrice}
                required
              >
                <FormNumberInput
                  name='insurePrice'
                  tooltipText='숫자만 입력하세요.'
                  value={String(formik.values.insurePrice)}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField
                label='부가세'
                error={formik.touched.addtax && formik.errors.addtax}
                required
              >
                <FormNumberInput
                  name='addtax'
                  tooltipText='숫자만 입력하세요.'
                  value={String(formik.values.addtax)}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField
                label='질가산료'
                error={formik.touched.qladCharge && formik.errors.qladCharge}
                required
              >
                <FormNumberInput
                  name='qladCharge'
                  tooltipText='숫자만 입력하세요.'
                  value={String(formik.values.qladCharge)}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField
                label='기준수가'
                error={formik.touched.stndPrice && formik.errors.stndPrice}
                required
              >
                <FormNumberInput
                  name='stndPrice'
                  tooltipText='숫자만 입력하세요.'
                  value={String(formik.values.stndPrice)}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField
                label='최저수가'
                error={
                  formik.touched.lowestCharge && formik.errors.lowestCharge
                }
                required
              >
                <FormNumberInput
                  name='lowestCharge'
                  tooltipText='숫자만 입력하세요.'
                  value={String(formik.values.lowestCharge)}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField
                label='상대가치 질가산점수'
                error={
                  formik.touched.relatValueQladPoint &&
                  formik.errors.relatValueQladPoint
                }
                required
              >
                <FormNumberInput
                  name='relatValueQladPoint'
                  tooltipText='숫자만 입력하세요.'
                  value={String(formik.values.relatValueQladPoint)}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
              <FormField
                label='질가산료 합'
                error={
                  formik.touched.totalQladCharge &&
                  formik.errors.totalQladCharge
                }
                required
              >
                <FormNumberInput
                  name='totalQladCharge'
                  tooltipText='숫자만 입력하세요.'
                  value={String(formik.values.totalQladCharge)}
                  onChange={formik.handleChange}
                  readOnly={saveType !== 'new'}
                />
              </FormField>
            </FormRow>
          </Form>
        </TwGridBox>
      </div>
    </TwPgContentInner>
  )
}

export default Page
