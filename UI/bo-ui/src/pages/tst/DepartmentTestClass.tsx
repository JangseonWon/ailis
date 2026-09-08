// ID - TST_DEPT_TST_ITEM_CATE_MNG
import {
  DeptGrpItmResDto,
  DeptGrpItmTstResDto,
  DeptTstItmCateResDto,
} from '@/core/dto/tst/deptTstItm.dto'
import deptTstItmService from '@/core/services/tst/deptTstItm.service'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormCheckboxGroups,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
} from '@components/index'
import AuthButton from '@components/shared/button/AuthButton'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import {
  IconChevronDoubleLeft,
  IconChevronDoubleRight,
} from '@components/shared/icons'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useDeptGroupItem } from '@hooks/tst/departmentTestClass/useDeptGrpItm'
import { useDeptGrpItmTst } from '@hooks/tst/departmentTestClass/useDeptGrpItmTst'
import {
  useDeptCd,
  useHandleDeptGroup,
} from '@hooks/tst/departmentTestClass/useDeptTstClass'
import { useMediumCateTstCd } from '@hooks/tst/testCate/useTstCate'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'

import React, { useCallback, useEffect, useState } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '부서 검사종목 분류'
  const { pathname } = useLocation()
  const { deptOption } = useDeptCd()
  const { pageHistoryUpdate } = usePageHistoryStore()
  const [selectedDeptCd, setSelectedDeptCd] = useState<string>('')
  const [allowApiByDeptCd, setAllowApiByDeptCd] = useState<boolean>(false)
  const [selectedDeptTstRow, setSelectedDeptTstRow] = useState<
    DeptTstItmCateResDto[]
  >([])
  const [selectedDeptGrpItmTstRow, setSelectedDeptGrpItmTstRow] = useState<
    DeptGrpItmTstResDto[]
  >([])
  const [deptGrpItmTstData, setDeptGrpItmTstData] = useState<
    DeptGrpItmTstResDto[]
  >([])
  const { useCodeOptions } = useSystemCode(['TC'])
  const largeCateOptions = useCodeOptions('TC')
  const [largeCateCd, setLargeCateCd] = useState('')
  const [mediumCateCd, setMediumCateCd] = useState('')
  const { mediumCateTstCdList } = useMediumCateTstCd(largeCateCd)
  const mediumCateOptions =
    mediumCateTstCdList?.map(item => ({
      label: item.cateNm,
      value: item.tstMediumCateCd,
    })) ?? []

  const largeCateOptionsWithAll = [
    { label: '전체', value: '' },
    ...largeCateOptions,
  ]
  const mediumCateOptionsWithAll = [
    { label: '전체', value: '' },
    ...mediumCateOptions,
  ]

  const {
    handleRowSelect,
    deptGrpColumn,
    deptTstItmColumn,
    btnsList,
    selectedRow,
    formData,
    handleFormChange,
    setFormData,
    apiParams,
    isCreateMode,
  } = useHandleDeptGroup(selectedDeptCd)
  const {
    deptGrpItmApiParams,
    deptGrpItmColumn,
    deptGrpItmformData,
    btnList,
    deptGrpItmHandleFormChange,
    setDeptGrpItmFormData,
    handleDeptGrpItmRowSelect,
    selectDeptGrpItmRow,
    refreshTable,
    isCreateMode: isDeptGroupItemCreateMode,
  } = useDeptGroupItem(selectedDeptCd, selectedRow?.tstCateCd)
  const {
    deptGrpItmTstApiParams,
    deptGrpItmTstColumn,
    handleDelete,
    handleAdd,
    itemParams,
  } = useDeptGrpItmTst(
    selectedDeptCd,
    selectedRow?.tstCateCd,
    selectDeptGrpItmRow?.tstCateItemCd,
    setSelectedDeptTstRow,
    largeCateCd,
    mediumCateCd,
    refreshTable,
    deptGrpItmTstData
  )

  const handleValueChange = (value: DeptGrpItmTstResDto[] | any) => {
    if (Array.isArray(value)) {
      setDeptGrpItmTstData(value)
    } else {
      setDeptGrpItmTstData([])
    }
  }

  const isDeptSelected = allowApiByDeptCd && !!selectedDeptCd
  const isTbl1Selected = !!selectedRow
  const isTbl2Selected = !!selectDeptGrpItmRow

  const emptyMessage = useCallback(() => customEmptyMessageThin(), [])
  useEffect(() => {
    setSelectedDeptGrpItmTstRow([])
    setSelectedDeptTstRow([])
  }, [selectDeptGrpItmRow?.tstCateItemCd]) // 항목 코드가 변경될 때마다 실행

  // 부서 분류그룹이 변경될 때도 초기화
  useEffect(() => {
    setSelectedDeptGrpItmTstRow([])
    setSelectedDeptTstRow([])
  }, [selectedRow?.tstCateCd]) // 분류그룹이 변경될 때마다 실행

  // 부서가 변경될 때도 초기화
  useEffect(() => {
    setSelectedDeptGrpItmTstRow([])
    setSelectedDeptTstRow([])
  }, [selectedDeptCd])
  useEffect(() => {
    setMediumCateCd('')
  }, [largeCateCd])

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])
  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <div className='grid grid-cols-[1fr_72px_25%] gap-4'>
            <TwGridBox>
              <Form>
                <FormRow>
                  <FormField label='검사부서'>
                    <FormSelect
                      options={deptOption}
                      optionLabel={'label'}
                      optionValue={'value'}
                      onChange={e => {
                        const deptCd = e.value

                        setSelectedDeptCd(deptCd)

                        if (!deptCd) {
                          setAllowApiByDeptCd(false)
                          setSelectedDeptTstRow([])
                          setSelectedDeptGrpItmTstRow([])
                        } else {
                          setAllowApiByDeptCd(true)
                        }
                      }}
                      value={selectedDeptCd}
                    />
                  </FormField>
                </FormRow>
              </Form>

              <div className='grid grid-cols-3 gap-8'>
                <TwGridBox>
                  {/* ApiDataTable s */}
                  <div className='min-h-[535px]'>
                    <ApiDataTable
                      // apiData={deptGroup}
                      // api={deptTstItmService.getDeptGrpByDeptCd}
                      // params={apiParams}
                      // allowApiCall={isDeptSelected}
                      // columns={deptGrpColumn}
                      // emptyMessage={emptyMessage}
                      // scrollHeight='535px'
                      // title='부서 분류그룹'
                      // selectionMode={'single'}
                      // onSelectionChange={handleRowSelect}
                      // isHideTotal
                      // dataKey={'uniqueKey'}
                      // selection={selectedRow}
                      key={`dept-grp-${selectedDeptCd || 'empty'}`}
                      api={deptTstItmService.getDeptGrpByDeptCd}
                      params={apiParams}
                      allowApiCall={isDeptSelected}
                      columns={deptGrpColumn}
                      emptyMessage={emptyMessage}
                      scrollHeight='535px'
                      title='부서 분류그룹'
                      selectionMode='single'
                      onSelectionChange={handleRowSelect}
                      isHideTotal
                      dataKey={'uniqueKey'}
                      selection={selectedRow}
                    />
                  </div>
                  {/* ApiDataTable e */}
                  <div className='flex justify-end'>
                    <FormBtns btnsList={btnsList} />
                  </div>
                  <Form>
                    <FormRow dlClass='grid-cols-[25%_75%]' rowType='custom'>
                      <FormField label='분류그룹'>
                        <FormInput
                          name={'tstCateCd'}
                          className='max-w-[100px]'
                          disabled={!isCreateMode}
                          placeholder='코드'
                          value={formData.tstCateCd || ''}
                          onChange={e => handleFormChange(e)}
                        />
                        <FormInput
                          name={'tstCateNm'}
                          placeholder='분류그룹명'
                          value={formData.tstCateNm || ''}
                          onChange={e => handleFormChange(e)}
                        />
                      </FormField>
                      <FormField label='정렬순서'>
                        <FormInput
                          keyfilter='int'
                          name='sortOrder'
                          value={String(formData.sortOrder || 0)} // 화면에는 string으로 전달
                          onChange={e => {
                            const value = parseInt(e.target.value || '0', 10) // 변경 시 number로 변환
                            setFormData(prev => ({ ...prev, sortOrder: value }))
                          }}
                        />
                        <FormCheckboxGroups
                          inputData={[
                            { val: 'dupAllowYn', txt: '중복항목 허용' },
                          ]}
                          value={formData.dupAllowYn ? ['dupAllowYn'] : []}
                          onChange={e => {
                            const checkedValues: string[] = e.value // e.value는 string[]
                            setFormData(prev => ({
                              ...prev,
                              dupAllowYn: checkedValues.includes('dupAllowYn'), // boolean으로 변환
                            }))
                          }}
                        />
                      </FormField>
                    </FormRow>
                  </Form>
                </TwGridBox>

                <TwGridBox>
                  {/* ApiDataTable s */}
                  <div className='min-h-[535px]'>
                    <ApiDataTable
                      key={`dept-grp-item-${selectedRow?.tstCateCd || 'none'}`}
                      api={deptTstItmService.getDeptGroupItem}
                      columns={deptGrpItmColumn}
                      params={deptGrpItmApiParams}
                      emptyMessage={emptyMessage}
                      allowApiCall={isDeptSelected && isTbl1Selected}
                      scrollHeight='535px'
                      title='부서 분류그룹 항목'
                      isHideTotal
                      selectionMode='single'
                      dataKey={'uniqueKey'}
                      onSelectionChange={handleDeptGrpItmRowSelect}
                      selection={selectDeptGrpItmRow}
                    />
                  </div>
                  {/* ApiDataTable e */}
                  <div className='flex justify-end'>
                    <FormBtns btnsList={btnList} />
                  </div>
                  <Form>
                    <FormRow dlClass='grid-cols-[25%_75%]' rowType='custom'>
                      <FormField label='분류항목'>
                        <FormInput
                          className='max-w-[100px]'
                          name={'tstCateItemCd'}
                          disabled={!isDeptGroupItemCreateMode}
                          placeholder='코드'
                          value={deptGrpItmformData.tstCateItemCd || ''}
                          onChange={e => deptGrpItmHandleFormChange(e)}
                        />
                        <FormInput
                          name={'tstCateItemNm'}
                          placeholder='분류항목명'
                          value={deptGrpItmformData.tstCateItemNm || ''}
                          onChange={e => deptGrpItmHandleFormChange(e)}
                        />
                      </FormField>
                      <FormField label='정렬순서'>
                        <FormInput
                          name={'sortOrder'}
                          keyfilter={'int'}
                          value={String(deptGrpItmformData.sortOrder || 0)}
                          onChange={e => {
                            const value = parseInt(e.target.value || '0', 10)
                            setDeptGrpItmFormData(prevState => ({
                              ...prevState,
                              sortOrder: value,
                            }))
                          }}
                        />
                      </FormField>
                    </FormRow>
                  </Form>
                </TwGridBox>

                <TwGridBox>
                  {/* ApiDataTable s */}
                  <ApiDataTable
                    key={`dept-grp-itm-tst-${selectedRow?.tstCateCd || 'none'}-${selectDeptGrpItmRow?.tstCateItemCd || 'none'}`}
                    api={deptTstItmService.getDeptGrpItmTst}
                    emptyMessage={emptyMessage}
                    scrollHeight='660px'
                    title='분류항목 검사종목'
                    allowApiCall={
                      isDeptSelected && isTbl1Selected && isTbl2Selected
                    }
                    isHideTotal
                    params={deptGrpItmTstApiParams}
                    columns={deptGrpItmTstColumn}
                    selectionMode={'multiple'}
                    selection={selectedDeptGrpItmTstRow}
                    dataKey={'deptGrpItmTstId'}
                    onSelectionChange={e =>
                      setSelectedDeptGrpItmTstRow(e.value)
                    }
                    onValueChange={handleValueChange}
                  />
                  {/* ApiDataTable e */}
                </TwGridBox>
              </div>
            </TwGridBox>

            <div className='flex flex-col items-center justify-center gap-[8px]'>
              <AuthButton
                severity='info'
                outlined
                onClick={() =>
                  handleAdd({
                    selectedRows: Array.isArray(selectedDeptTstRow)
                      ? selectedDeptTstRow
                      : selectedDeptTstRow
                        ? [selectedDeptTstRow]
                        : [],
                  })
                }
                authorities={['AU_BOM']}
              >
                <IconChevronDoubleLeft />
                추가
              </AuthButton>
              <AuthButton
                severity='info'
                outlined
                onClick={() =>
                  handleDelete({
                    selectedRows: Array.isArray(selectedDeptGrpItmTstRow)
                      ? selectedDeptGrpItmTstRow
                      : selectedDeptGrpItmTstRow
                        ? [selectedDeptGrpItmTstRow]
                        : [],
                  })
                }
                authorities={['AU_BOM']}
              >
                삭제
                <IconChevronDoubleRight />
              </AuthButton>
            </div>
            <TwGridBox>
              <Form>
                <FormRow dlClass='grid-cols-[25%_75%]' rowType='custom'>
                  <FormField label='검사분류'>
                    <FormSelect
                      options={largeCateOptionsWithAll}
                      optionLabel={'label'}
                      optionValue={'value'}
                      onChange={e => {
                        setSelectedDeptTstRow([])
                        setLargeCateCd(e.value)
                      }}
                      value={largeCateCd}
                    />
                    <FormSelect
                      options={mediumCateOptionsWithAll}
                      optionLabel={'label'}
                      optionValue={'value'}
                      onChange={e => {
                        setSelectedDeptTstRow([])
                        setMediumCateCd(e.value)
                      }}
                      value={mediumCateCd}
                    />
                  </FormField>
                </FormRow>
              </Form>
              {/* ApiDataTable s */}
              <ApiDataTable
                key={`dept-tst-itm-${selectedRow?.tstCateCd || 'none'}-${selectDeptGrpItmRow?.tstCateItemCd || 'none'}`}
                api={deptTstItmService.getDeptTstItm}
                columns={deptTstItmColumn}
                emptyMessage={emptyMessage}
                scrollHeight='660px'
                params={itemParams}
                title='부서 검사종목'
                isHideTotal
                allowApiCall={isDeptSelected}
                dataKey={'tstCd'}
                selectionMode={'multiple'}
                selection={selectedDeptTstRow}
                onSelectionChange={e => setSelectedDeptTstRow(e.value)}
              />
              {/* ApiDataTable e */}
            </TwGridBox>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
