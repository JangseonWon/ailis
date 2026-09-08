// ID - TST_REF_ITEM_MNG
import tstReferenceService from '@/core/services/tst/tstReference.service'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormCheckboxGroups,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormTextarea,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useTstReference } from '@hooks/tst/tstReference/useTstReference'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useCallback, useEffect, useMemo } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '검사 참조항목'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  const {
    selectedRow,
    values,
    formData,
    dtColumns,
    topBtns,
    apiParams,
    isCreateMode,
    refCategoryOptions,
    refTypeOptions,
    handleRowSelect,
    isPaginated,
    handleSave,
    handleFormChange,
    handleSearchChange,
    handleSearchReset,
    submitForm,
  } = useTstReference()

  const emptyMessage = useCallback(() => customEmptyMessageThin(), [])

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  // 참조분류 옵션 (검색용 - 전체 포함)
  const searchRefCategoryOptions = useMemo(
    () => [{ label: '전체', value: '' }, ...refCategoryOptions],
    [refCategoryOptions]
  )

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow>
              <FormField label='참조분류'>
                <FormSelect
                  name='refCateCd'
                  onChange={handleSearchChange}
                  optionLabel='label'
                  optionValue='value'
                  options={searchRefCategoryOptions}
                  value={values.refCateCd}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            initialize={handleSearchReset}
            submitForm={submitForm}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            api={tstReferenceService.getAllReferences}
            columns={dtColumns}
            dataKey='refCd'
            emptyMessage={emptyMessage}
            isPaginator={isPaginated}
            onSelectionChange={handleRowSelect}
            params={apiParams}
            scrollHeight='440px'
            selection={selectedRow}
            selectionMode='single'
            topBtns={topBtns}
            isHideTotal
          />
          {/* ApiDataTable e */}

          <div className='flex justify-end'>
            <FormBtns btnsList={[{ key: 'save', action: handleSave, authorities: ['AU_BOM'] }]} />
          </div>

          <Form>
            <FormRow
              dlClass='grid-cols-[10%_40%_10%_15%_10%_15%]'
              rowType='custom'
            >
              <FormField label='참조코드' required>
                <FormInput
                  disabled={!isCreateMode}
                  onChange={e => handleFormChange('refCd', e.target.value)}
                  value={formData?.refCd || ''}
                />
              </FormField>
              <FormField label='분류' required>
                <FormSelect
                  name='refCateCd'
                  onChange={e => handleFormChange('refCateCd', e.value)}
                  optionLabel='label'
                  optionValue='value'
                  options={refCategoryOptions}
                  value={formData?.refCateCd || ''}
                />
              </FormField>
              <FormField label='정렬순서'>
                <FormInput
                  keyfilter='int'
                  onChange={e =>
                    handleFormChange('sortOrder', Number(e.target.value) || 0)
                  }
                  value={String(formData?.sortOrder ?? '')}
                />
              </FormField>
            </FormRow>

            <FormRow rowType='half'>
              <FormField label='참조명(한글)' required>
                <FormInput
                  onChange={e => handleFormChange('refNm', e.target.value)}
                  value={formData?.refNm || ''}
                />
              </FormField>
              <FormField label='참조명(영문)' required>
                <FormInput
                  onChange={e => handleFormChange('refEngNm', e.target.value)}
                  value={formData?.refEngNm || ''}
                />
              </FormField>
              <FormField label='참조약어(한글)'>
                <FormInput
                  onChange={e => handleFormChange('refAbbrNm', e.target.value)}
                  value={formData?.refAbbrNm || ''}
                />
              </FormField>
              <FormField label='참조약어(영문)'>
                <FormInput
                  onChange={e =>
                    handleFormChange('refEngAbbrNm', e.target.value)
                  }
                  value={formData?.refEngAbbrNm || ''}
                />
              </FormField>
            </FormRow>

            <FormRow rowType='quarter'>
              <FormField label='입력형태' required>
                <FormSelect
                  onChange={e => handleFormChange('refType', e.value)}
                  optionLabel='label'
                  optionValue='value'
                  options={refTypeOptions}
                  value={formData?.refType || ''}
                />
              </FormField>
              <FormField label='입력길이'>
                <FormInput
                  keyfilter='int'
                  onChange={e =>
                    handleFormChange('refSize', Number(e.target.value) || 0)
                  }
                  value={String(formData?.refSize ?? '')}
                />
              </FormField>
              <FormField label='입력범위확인'>
                <div className='flex items-center gap-2'>
                  <FormInput
                    keyfilter='int'
                    onChange={e =>
                      handleFormChange('refMinVal', Number(e.target.value) || 0)
                    }
                    value={String(formData?.refMinVal ?? '')}
                  />
                  <span>~</span>
                  <FormInput
                    keyfilter='int'
                    onChange={e =>
                      handleFormChange('refMaxVal', Number(e.target.value) || 0)
                    }
                    value={String(formData?.refMaxVal ?? '')}
                  />
                  <FormCheckboxGroups
                    inputData={[{ val: 'rangeChk' }]}
                    onChange={e =>
                      handleFormChange(
                        'rangeChkYn',
                        e.value.includes('rangeChk')
                      )
                    }
                    value={formData?.rangeChkYn ? ['rangeChk'] : []}
                  />
                </div>
              </FormField>
              <FormField label='포맷'>
                <FormInput
                  onChange={e => handleFormChange('dataFormat', e.target.value)}
                  value={formData?.dataFormat || ''}
                />
              </FormField>
            </FormRow>

            <FormRow rowType='half'>
              <FormField label='기본값'>
                <FormTextarea
                  onChange={e => handleFormChange('dftData', e.target.value)}
                  rows={5}
                  value={formData?.dftData || ''}
                />
              </FormField>
              <FormField label='기본값(영문)'>
                <FormTextarea
                  onChange={e => handleFormChange('dftEngData', e.target.value)}
                  rows={5}
                  value={formData?.dftEngData || ''}
                />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
