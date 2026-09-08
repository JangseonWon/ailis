// ID - TST_ITEM_SPCM_MNG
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
import { IconSearch } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useTstSpecimen } from '@hooks/tst/tstItem/tstSpecimen/useTstSpecimen'
import { TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'

interface TabTestGeneProps {
  selectedItem: TestItemListResponse | null
  activeIndex: number
}
function Page({ selectedItem, activeIndex }: TabTestGeneProps) {
  const {
    apiParams,
    formik,
    dtColumns,
    topBtns,
    handleSelectChange,
    handleNullableFieldChange,
    gridEmptyMessage,
    spcmCateOptions,
    getTstSpecimenDetail,
    handleSpcmCateChange,
    spcmOptions,
    containerOptions,
    spcmCateCd,
  } = useTstSpecimen({
    selectedItem,
    activeIndex,
  })
  const { openDialog: openSpcmDescDialog } = useDialog(
    DialogType.SpcmDescEditDlg
  )
  const { openDialog: openSpcmCautionDialog } = useDialog(
    DialogType.SpcmCautionEditDlg
  )

  const handleOpenSpcmDesclModal = () => {
    openSpcmDescDialog({
      data: {
        fieldType: 'korean',
        initialValue: formik.values.spcmDesc || '',
      },
      actions: {
        onConfirm: (value: string) => {
          formik.setFieldValue('spcmDesc', value)
        },
      },
    })
  }
  const handleOpenEngSpcmDesclModal = () => {
    openSpcmDescDialog({
      data: {
        fieldType: 'english',
        initialValue: formik.values.engDesc || '',
      },
      actions: {
        onConfirm: (value: string) => {
          formik.setFieldValue('engDesc', value)
        },
      },
    })
  }

  const handleOpenSpcmCautionModal = () => {
    openSpcmCautionDialog({
      data: {
        fieldType: 'korean',
        initialValue: formik.values.caution || '',
      },
      actions: {
        onConfirm: (value: string) => {
          formik.setFieldValue('caution', value)
        },
      },
    })
  }
  const handleOpenEngSpcmCautionModal = () => {
    openSpcmCautionDialog({
      data: {
        fieldType: 'english',
        initialValue: formik.values.engCaution || '',
      },
      actions: {
        onConfirm: (value: string) => {
          formik.setFieldValue('engCaution', value)
        },
      },
    })
  }

  return (
    <TwPgContentInner>
      <div className='grid grid-cols-[1fr_55%] gap-8'>
        <TwGridBox>
          {/* ApiDataTable s */}
          <ApiDataTable
            api={tstItemService.getTstSpecimen}
            params={apiParams}
            columns={dtColumns}
            emptyMessage={gridEmptyMessage}
            isHideTotal
            dataKey={'uniqueKey'}
            selectionMode={'single'}
            onRowClick={e => {
              getTstSpecimenDetail(e.data.spcmId)
            }}
          />
          {/* ApiDataTable e */}
        </TwGridBox>
        <TwGridBox>
          <div className='flex justify-end'>
            <FormBtns btnsList={topBtns} />
          </div>
          <Form>
            <FormRow dlClass='grid-cols-[30%_70%]' rowType='custom'>
              <FormField
                label='검체'
                required
                error={formik.touched.spcmCd && formik.errors.spcmCd}
              >
                <FormSelect
                  optionValue={'value'}
                  optionLabel={'label'}
                  options={spcmCateOptions}
                  name={'spcmCateCd'}
                  onChange={handleSpcmCateChange}
                  value={spcmCateCd}
                />
                <FormSelect
                  value={formik.values.spcmCd || ''}
                  optionLabel={'label'}
                  optionValue={'value'}
                  name={'spcmCd'}
                  onChange={handleSelectChange('spcmCd')}
                  options={spcmOptions}
                />
                <FormCheckboxGroups
                  inputData={[{ val: 'true', txt: '필수여부' }]}
                  value={formik.values.estlYn ? ['true'] : []}
                  name={'estlYn'}
                  onChange={e => {
                    const isChecked = e.value?.includes('true')
                    formik.setFieldValue('estlYn', isChecked)
                  }}
                />
              </FormField>
              <FormField
                label='보관방법(한글)'
                error={formik.touched.strgMethod && formik.errors.strgMethod}
              >
                <FormInput
                  name={'strgMethod'}
                  value={formik.values.strgMethod || ''}
                  // options={}
                  onBlur={formik.handleBlur}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField
                label='보관방법(영문)'
                error={
                  formik.touched.engStrgMethod && formik.errors.engStrgMethod
                }
              >
                <FormInput
                  name={'engStrgMethod'}
                  value={formik.values.engStrgMethod || ''}
                  // options={}
                  onBlur={formik.handleBlur}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField
                label='검체용기'
                error={formik.touched.spcmCntnCd && formik.errors.spcmCntnCd}
              >
                <FormSelect
                  value={formik.values.spcmCntnCd || ''}
                  name={'spcmCntnCd'}
                  optionLabel={'label'}
                  optionValue={'value'}
                  options={containerOptions}
                  onBlur={formik.handleBlur}
                  onChange={handleSelectChange('spcmCntnCd')}
                />
              </FormField>
              <FormField
                label={'순서'}
                error={formik.touched.sortOrder && formik.errors.sortOrder}
              >
                <FormInput
                  keyfilter={'int'}
                  value={String(formik.values.sortOrder || 0)}
                  name={'sortOrder'}
                  onChange={e => {
                    const value = parseInt(e.target.value || '0', 10)
                    formik.setFieldValue('sortOrder', value)
                  }}
                />
              </FormField>
              <FormField
                label='채취량(한글)'
                error={formik.touched.takeQnty && formik.errors.takeQnty}
              >
                <FormInput
                  value={formik.values.takeQnty || ''}
                  name={'takeQnty'}
                  onBlur={formik.handleBlur}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField
                label='채취량(영문)'
                error={formik.touched.engTakeQnty && formik.errors.engTakeQnty}
              >
                <FormInput
                  value={formik.values.engTakeQnty || ''}
                  name={'engTakeQnty'}
                  onBlur={formik.handleBlur}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='채취방법(한글)'>
                <FormInput
                  value={formik.values.takeMethod || ''}
                  name={'takeMethod'}
                  onBlur={formik.handleBlur}
                  onChange={handleNullableFieldChange('takeMethod')}
                />
              </FormField>
              <FormField label='채취방법(영문)'>
                <FormInput
                  value={formik.values.engTakeMethod || ''}
                  name={'engTakeMethod'}
                  onBlur={formik.handleBlur}
                  onChange={handleNullableFieldChange('engTakeMethod')}
                />
              </FormField>
              <FormField
                label='소요량(한글)'
                error={formik.touched.useQnty && formik.errors.useQnty}
              >
                <FormInput
                  value={formik.values.useQnty || ''}
                  name={'useQnty'}
                  onBlur={formik.handleBlur}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField
                label='소요량(영문)'
                error={formik.touched.engUseQnty && formik.errors.engUseQnty}
              >
                <FormInput
                  value={formik.values.engUseQnty || ''}
                  name={'engUseQnty'}
                  onBlur={formik.handleBlur}
                  onChange={formik.handleChange}
                />
              </FormField>
              <FormField label='안전성(한글)'>
                <FormInput
                  value={formik.values.spcmStbl || ''}
                  name={'spcmStbl'}
                  onBlur={formik.handleBlur}
                  onChange={handleNullableFieldChange('spcmStbl')}
                />
              </FormField>
              <FormField label='안전성(영문)'>
                <FormInput
                  value={formik.values.engSpcmStbl || ''}
                  name={'engSpcmStbl'}
                  onBlur={formik.handleBlur}
                  onChange={handleNullableFieldChange('engSpcmStbl')}
                />
              </FormField>
              <FormField
                label='설명(한글)'
                error={formik.touched.spcmDesc && formik.errors.spcmDesc}
              >
                <div className='flex w-full gap-2'>
                  <FormInput
                    className={'flex-1'}
                    value={formik.values.spcmDesc || ''}
                    name={'spcmDesc'}
                    onBlur={formik.handleBlur}
                    onChange={formik.handleChange}
                    readOnly
                  />
                  <button
                    className='h-8 px-2 text-gray-500 hover:text-gray-700'
                    onClick={handleOpenSpcmDesclModal}
                    type='button'
                  >
                    <IconSearch size={20} />
                  </button>
                </div>
              </FormField>
              <FormField label='설명(영문)'>
                <div className='flex w-full gap-2'>
                  <FormInput
                    className={'flex-1'}
                    value={formik.values.engDesc || ''}
                    name={'engDesc'}
                    onBlur={formik.handleBlur}
                    onChange={handleNullableFieldChange('engDesc')}
                    readOnly
                  />
                  <button
                    className='h-8 px-2 text-gray-500 hover:text-gray-700'
                    onClick={handleOpenEngSpcmDesclModal}
                    type='button'
                  >
                    <IconSearch size={20} />
                  </button>
                </div>
              </FormField>
              <FormField
                label='주의사항(한글)'
                error={formik.touched.caution && formik.errors.caution}
              >
                <div className={'flex w-full gap-2'}>
                  <FormInput
                    className={'flex-1'}
                    value={formik.values.caution || ''}
                    name={'caution'}
                    onBlur={formik.handleBlur}
                    onChange={formik.handleChange}
                    readOnly
                  />
                  <button
                    className='h-8 px-2 text-gray-500 hover:text-gray-700'
                    onClick={handleOpenSpcmCautionModal}
                    type='button'
                  >
                    <IconSearch size={20} />
                  </button>
                </div>
              </FormField>
              <FormField
                label='주의사항(영문)'
                error={formik.touched.engCaution && formik.errors.engCaution}
              >
                <div className={'flex w-full gap-2'}>
                  <FormInput
                    value={formik.values.engCaution || ''}
                    name={'engCaution'}
                    onBlur={formik.handleBlur}
                    onChange={formik.handleChange}
                    readOnly
                  />
                  <button
                    className='h-8 px-2 text-gray-500 hover:text-gray-700'
                    onClick={handleOpenEngSpcmCautionModal}
                    type='button'
                  >
                    <IconSearch size={20} />
                  </button>
                </div>
              </FormField>
            </FormRow>
          </Form>
        </TwGridBox>
      </div>
    </TwPgContentInner>
  )
}

export default Page
