// ID - TST_ITEM_BASIC_MNG
import { TestItemListResponse, TestItemResponse } from '@/core/dto/tst/tstItem.dto'
import systemCodeService from '@/core/services/system/systemCode.service'
import {
  Form,
  FormAutoInput,
  FormBtns,
  FormCheckboxGroups,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormTextarea,
} from '@components/index'
import FormNumberInput from '@components/shared/form/FormNumberInput'
import { IconSearch } from '@components/shared/icons'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useTabTestBasic } from '@hooks/tst/tstItem/basic/useTabTestBasic'
import { TwPgContentInner } from '@utils/tw-list-guide'
import dayjs from 'dayjs'
import React from 'react'

interface TabTestBasicProps {
  selectedItem: TestItemListResponse | null
  activeIndex: number
  setRefreshKey: React.Dispatch<React.SetStateAction<number>>
  copySourceTstCd: string | null
  clearCopySource: () => void
  onItemUpdated?: (item: TestItemResponse) => void
}

function Page({ selectedItem, activeIndex, setRefreshKey, copySourceTstCd, clearCopySource, onItemUpdated }: TabTestBasicProps) {
  const {
    formBtns,
    formik,
    largeCateOptions,
    mediumCateOptions,
    handleTstLargeCateCdChange,
    insuApplyCdOptions,
    handleTstTatdayChange,
    tstCdBasicInfoArray,
    tstCdBasicInfoOptions,
    handleBasicInfoCheckBoxChange,
    rstTypeArray,
    rstTypeOptions,
    handleRstTypeCheckBoxChange,
    tstDayweekArray,
    tstDayweekOptions,
    handleTstDayweekCheckBoxChange,
    tstMethodCdDisplayName,
    handleTstMethodCdChange,
    isCreateMode,
  } = useTabTestBasic({ selectedItem, activeIndex, setRefreshKey, copySourceTstCd, clearCopySource, onItemUpdated })
  // 참고치 다이얼로그 관리
  const { openDialog: openRefValDialog } = useDialog(DialogType.RefValEditDlg)
  // 임상의의 다이얼로그 관리
  const { openDialog: openClncSgnfDialog } = useDialog(
    DialogType.ClncSgnfEditDlg
  )
  // 설명 다이얼로그 관리
  const { openDialog: openTestDescDialog } = useDialog(
    DialogType.TestDescEditDlg
  )

  // 참고치 모달 열기 핸들러
  const handleOpenRefValModal = () => {
    openRefValDialog({
      data: {
        fieldType: 'korean',
        initialValue: formik.values.refVal || '',
      },
      actions: {
        onConfirm: (value: string) => {
          formik.setFieldValue('refVal', value)
        },
      },
    })
  }

  const handleOpenEngRefValModal = () => {
    openRefValDialog({
      data: {
        fieldType: 'english',
        initialValue: formik.values.engRefVal || '',
      },
      actions: {
        onConfirm: (value: string) => {
          formik.setFieldValue('engRefVal', value)
        },
      },
    })
  }

  // 임상의의 모달 열기 핸들러
  const handleOpenClncSgnfModal = () => {
    openClncSgnfDialog({
      data: {
        fieldType: 'korean',
        initialValue: formik.values.clncSgnf || '',
      },
      actions: {
        onConfirm: (value: string) => {
          formik.setFieldValue('clncSgnf', value)
        },
      },
    })
  }

  const handleOpenEngClncSgnfModal = () => {
    openClncSgnfDialog({
      data: {
        fieldType: 'english',
        initialValue: formik.values.engClncSgnf || '',
      },
      actions: {
        onConfirm: (value: string) => {
          formik.setFieldValue('engClncSgnf', value)
        },
      },
    })
  }

  // 설명 모달 열기 핸들러
  const handleOpenTstDescModal = () => {
    openTestDescDialog({
      data: {
        fieldType: 'korean',
        initialValue: formik.values.tstDesc || '',
      },
      actions: {
        onConfirm: (value: string) => {
          formik.setFieldValue('tstDesc', value)
        },
      },
    })
  }

  const handleOpenEngTstDescModal = () => {
    openTestDescDialog({
      data: {
        fieldType: 'english',
        initialValue: formik.values.tstEngDesc || '',
      },
      actions: {
        onConfirm: (value: string) => {
          formik.setFieldValue('tstEngDesc', value)
        },
      },
    })
  }

  return (
    <TwPgContentInner>
      <div className='flex justify-end'>
        <FormBtns btnsList={formBtns} />
      </div>
      <Form>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField
            label='검사코드'
            required
            error={formik.touched.tstCd && formik.errors.tstCd}
          >
            <FormInput
              name='tstCd'
              value={formik.values.tstCd || ''}
              onChange={formik.handleChange}
              disabled={!isCreateMode}
            />
            <FormCheckboxGroups
              name='tstCdBasicInfo'
              value={tstCdBasicInfoArray}
              inputData={tstCdBasicInfoOptions}
              onChange={handleBasicInfoCheckBoxChange}
            />
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
          <FormField
            label='시작일'
            required
            error={formik.touched.startDt && formik.errors.startDt}
          >
            <FormDate
              name='startDt'
              value={
                formik.values.startDt
                  ? dayjs(formik.values.startDt).toDate()
                  : null
              }
              onChange={formik.handleChange}
            />
          </FormField>
          <FormField
            label='종료일'
            required
            error={formik.touched.endDt && formik.errors.endDt}
          >
            <FormDate
              name='endDt'
              value={
                formik.values.endDt ? dayjs(formik.values.endDt).toDate() : null
              }
              onChange={formik.handleChange}
            />
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField
            label='검사분류'
            required
            error={
              formik.touched.tstMediumCateCd && formik.errors.tstMediumCateCd
            }
          >
            <FormSelect
              name='tstLargeCateCd'
              options={largeCateOptions || []}
              value={formik.values.tstLargeCateCd}
              onChange={handleTstLargeCateCdChange}
              optionLabel='label'
              optionValue='value'
              placeholder='선택'
            />
            <FormSelect
              name='tstMediumCateCd'
              options={mediumCateOptions || []}
              value={formik.values.tstMediumCateCd}
              onChange={formik.handleChange}
              optionLabel='label'
              optionValue='value'
              placeholder='선택'
            />
          </FormField>
          <FormField
            label='검사명(한글)'
            required
            error={formik.touched.tstNm && formik.errors.tstNm}
          >
            <FormInput
              name='tstNm'
              value={formik.values.tstNm || ''}
              onChange={formik.handleChange}
            />
          </FormField>
          <FormField
            label='검사명(영문)'
            required
            error={formik.touched.tstEngNm && formik.errors.tstEngNm}
          >
            <FormInput
              name='tstEngNm'
              value={formik.values.tstEngNm || ''}
              onChange={formik.handleChange}
            />
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
          <FormField
            label='약어(한글)'
            required
            error={formik.touched.tstAbbrNm && formik.errors.tstAbbrNm}
          >
            <FormInput
              name='tstAbbrNm'
              value={formik.values.tstAbbrNm || ''}
              onChange={formik.handleChange}
            />
          </FormField>
          <FormField
            label='약어(영문)'
            required
            error={formik.touched.tstEngAbbrNm && formik.errors.tstEngAbbrNm}
          >
            <FormInput
              name='tstEngAbbrNm'
              value={formik.values.tstEngAbbrNm || ''}
              onChange={formik.handleChange}
            />
          </FormField>
          <FormField label='GC명'>
            <FormInput
              name='tstIntNm'
              value={formik.values.tstIntNm || ''}
              onChange={formik.handleChange}
            />
          </FormField>
          <FormField label='결과전달 형태'>
            <FormCheckboxGroups
              name='rstTypeInfo'
              value={rstTypeArray}
              inputData={rstTypeOptions}
              onChange={handleRstTypeCheckBoxChange}
            />
          </FormField>
          <FormField label='검사소요일'>
            <FormNumberInput
              name='tstTatday'
              tooltipText='숫자만 입력하세요.'
              value={formik.values.tstTatday?.toString() || ''}
              onChange={handleTstTatdayChange}
            />
          </FormField>
          <FormField label='급여구분'>
            <FormSelect
              name='insuApplyCd'
              options={insuApplyCdOptions || []}
              value={formik.values.insuApplyCd || ''}
              onChange={formik.handleChange}
              optionLabel='label'
              optionValue='value'
              placeholder='선택'
            />
          </FormField>
          <FormField label='보험코드'>
            <FormInput
              name='insuCd'
              value={formik.values.insuCd || ''}
              onChange={formik.handleChange}
            />
          </FormField>
          <FormField label='보험분류'>
            <FormInput
              name='insuCateNo'
              value={formik.values.insuCateNo || ''}
              onChange={formik.handleChange}
            />
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField label='검사일'>
            <FormCheckboxGroups
              name='tstDayweek'
              value={tstDayweekArray}
              inputData={tstDayweekOptions}
              onChange={handleTstDayweekCheckBoxChange}
            />
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
          <FormField label='질병'>
            <FormInput
              name='diseaseCd'
              value={formik.values.diseaseCd || ''}
              onChange={formik.handleChange}
            />
          </FormField>
          <FormField label='검사방법'>
            <FormInput
              className='max-w-[100px]'
              disabled
              name='tstMethodCd'
              value={formik.values.tstMethodCd || ''}
              onChange={formik.handleChange}
            />
            <FormAutoInput
              appendTo='self'
              name='tstMethodCdSearch'
              value={tstMethodCdDisplayName}
              onChange={handleTstMethodCdChange}
              apiService={systemCodeService.getSystemCodeAutoCompleteList}
              additionalParams={{ cateCd: 'TM' }}
              displayField='cdNm'
              itemTemplate={(item: any) => `${item.cd} - ${item.cdNm}`}
              placeholder='검사방법 코드 또는 명칭 입력'
            />
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField label='임상의의(한글)'>
            <div className='flex w-full gap-2'>
              <FormTextarea
                className='flex-1'
                name='clncSgnf'
                onBlur={formik.handleBlur}
                onChange={formik.handleChange}
                rows={3}
                value={formik.values.clncSgnf || ''}
              />
            </div>
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField label='임상의의(영문)'>
            <div className='flex w-full gap-2'>
              <FormTextarea
                className='flex-1'
                name='engClncSgnf'
                onBlur={formik.handleBlur}
                onChange={formik.handleChange}
                rows={3}
                value={formik.values.engClncSgnf || ''}
              />
            </div>
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField label='설명(한글)'>
            <div className='flex w-full gap-2'>
              <FormTextarea
                className={'flex-1'}
                name='tstDesc'
                value={formik.values.tstDesc || ''}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                rows={3}
              />
            </div>
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField label='설명(영문)'>
            <div className={'flex w-full gap-2'}>
              <FormTextarea
                className={'flex-1'}
                name='tstEngDesc'
                value={formik.values.tstEngDesc || ''}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                rows={3}
              />
            </div>
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField label='참고치(한글)'>
            <div className='flex w-full gap-2'>
              <FormTextarea
                className={'flex-1'}
                name='refVal'
                value={formik.values.refVal || ''}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                rows={3}
              />
            </div>
          </FormField>
        </FormRow>
        <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
          <FormField label='참고치(영문)'>
            <div className={'flex w-full gap-2'}>
              <FormTextarea
                className={'flex-1'}
                name='engRefVal'
                value={formik.values.engRefVal || ''}
                onChange={formik.handleChange}
                onBlur={formik.handleBlur}
                rows={3}
              />
            </div>
          </FormField>
        </FormRow>
      </Form>
    </TwPgContentInner>
  )
}

export default Page
