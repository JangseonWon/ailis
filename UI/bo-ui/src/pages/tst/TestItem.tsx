import { TestItemResponse } from '@/core/dto/tst/tstItem.dto'
import tstItemService from '@/core/services/tst/tstItem.service'
import {
  ApiDataTable,
  Form,
  FormDlgSearch,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { DialogType } from '@enums/shared/common.enums'
import { useTstItem } from '@hooks/tst/tstItem/useTstItem'
import TabTestCode from '@pages/tst/TabTestCode'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { TabPanel, TabView } from 'primereact/tabview'
import React, { useCallback, useEffect, useMemo, useState } from 'react'
import { useLocation } from 'react-router-dom'
import TabTestBasic from './TabTestBasic'
import TabTestCharge from './TabTestCharge'
import TabTestDocument from './TabTestDocument'
import TabTestGene from './TabTestGene'
import TabTestReference from './TabTestReference'
import TabTestSpecimen from './TabTestSpecimen'

function Page() {
  const pageTitle = '검사종목'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const [refreshKey, setRefreshKey] = useState<number>(0)

  const {
    mediumOptions,
    largeOptions,
    values,
    searchParam,
    submitForm,
    handleInitializeSearch,
    useYnInputData,
    dtColumns,
    gridEmptyMessage,
    selectedTestItem,
    topBtns,
    setSelectedTestItem,
    activeIndex,
    handleTabChange,
    resetTabIndexIfNeeded,
    handleTstLargeCateCdChange,
    handleTstMediumCateCdChange,
    deptOptions,
    handleDeptCdChange,
    handleUseYnChange,
    handleChange,
    copySourceTstCd,
    clearCopySource,
  } = useTstItem()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  // ===== 그리드 row 클릭 - 상세 조회 =====
  const handleSelectionChange = useCallback(
    (e: any) => {
      if (e.value) {
        clearCopySource()
        resetTabIndexIfNeeded(e.value)
        setSelectedTestItem(e.value)
      }
    },
    [activeIndex, setSelectedTestItem, clearCopySource, resetTabIndexIfNeeded]
  )

  // ApiDataTable params (useMemo로 메모이제이션, 빈 keyword는 키 자체를 생략)
  const apiParams = useMemo(() => {
    const { keyword, ...rest } = searchParam
    return {
      ...rest,
      ...(keyword ? { keyword } : {}),
      _refreshKey: refreshKey,
    }
  }, [searchParam, refreshKey])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='분류'>
                <FormSelect
                  name='tstLargeCateCd'
                  value={values.tstLargeCateCd ?? ''}
                  options={largeOptions}
                  optionLabel='label'
                  optionValue='value'
                  onChange={handleTstLargeCateCdChange}
                />
                <FormSelect
                  name='tstMediumCateCd'
                  value={values.tstMediumCateCd ?? ''}
                  options={mediumOptions}
                  optionLabel='label'
                  optionValue='value'
                  onChange={handleTstMediumCateCdChange}
                />
              </FormField>
              <FormField label='검사부서'>
                <FormSelect
                  name='deptCd'
                  value={values.deptCd ?? ''}
                  options={deptOptions}
                  optionLabel='label'
                  optionValue='value'
                  onChange={handleDeptCdChange}
                />
              </FormField>
            </FormRow>
            <FormRow rowType='half'>
              <FormField label='검사코드/검사명'>
                <FormInput
                  name='keyword'
                  value={values.keyword ?? ''}
                  onChange={handleChange}
                  placeholder='검사코드 또는 검사명 입력'
                  enterAction={submitForm}
                  onFocus={e => e.target.select()}
                />
              </FormField>
              <FormField label='사용여부'>
                <FormRadioGroups
                  name='useYn'
                  value={values.useYn ?? ''}
                  inputData={useYnInputData}
                  onChange={handleUseYnChange}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            submitForm={submitForm}
            initialize={handleInitializeSearch}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[30%_1fr] gap-8'>
            {/* ApiDataTable s */}
            <ApiDataTable
              api={tstItemService.getTestItems}
              params={apiParams}
              columns={dtColumns}
              emptyMessage={gridEmptyMessage}
              dataKey='tstCd'
              selection={selectedTestItem}
              selectionMode='single'
              scrollHeight='920px'
              topBtns={topBtns}
              isHideTotal
              onSelectionChange={handleSelectionChange}
            />
            {/* ApiDataTable e */}

            <TabView activeIndex={activeIndex} onTabChange={handleTabChange}>
              <TabPanel header='기본정보'>
                <TabTestBasic
                  selectedItem={selectedTestItem}
                  activeIndex={activeIndex}
                  setRefreshKey={setRefreshKey}
                  copySourceTstCd={copySourceTstCd}
                  clearCopySource={clearCopySource}
                  onItemUpdated={(item: TestItemResponse) =>
                    setSelectedTestItem({
                      tstCd: item.tstCd,
                      tstNm: item.tstNm,
                      tstLargeCateCd: item.tstLargeCateCd,
                      tstLargeCateNm: '',
                      useYn: item.useYn,
                      tstSubYn: item.tstSubYn,
                      deptNm: null,
                    })
                  }
                />
              </TabPanel>
              {!!selectedTestItem?.tstCd && (
                <TabPanel header='기준수가'>
                  <TabTestCharge
                    selectedItem={selectedTestItem}
                    activeIndex={activeIndex}
                  />
                </TabPanel>
              )}
              {!!selectedTestItem?.tstCd && (
                <TabPanel header='검체'>
                  <TabTestSpecimen
                    selectedItem={selectedTestItem}
                    activeIndex={activeIndex}
                  />
                </TabPanel>
              )}
              {!!selectedTestItem?.tstCd && (
                <TabPanel header='참조항목'>
                  <TabTestReference selectedItem={selectedTestItem} />
                </TabPanel>
              )}
              {!!selectedTestItem?.tstCd && (
                <TabPanel header='유전자'>
                  <TabTestGene
                    selectedItem={selectedTestItem}
                    activeIndex={activeIndex}
                  />
                </TabPanel>
              )}
              {!!selectedTestItem?.tstCd && (
                <TabPanel header='필수서류'>
                  <TabTestDocument selectedItem={selectedTestItem} />
                </TabPanel>
              )}
              {!!selectedTestItem?.tstCd && selectedTestItem?.tstSubYn && (
                <TabPanel header='부속코드'>
                  <TabTestCode
                    activeIndex={activeIndex}
                    selectedItem={selectedTestItem}
                  />
                </TabPanel>
              )}
            </TabView>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
