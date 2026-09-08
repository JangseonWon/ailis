// ID - TST_DEPT_TST_ITEM_MNG
import deptTstItmService from '@/core/services/tst/deptTstItm.service'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormCheckboxGroups,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  FormTextarea,
  PageContent,
  PageTitle,
} from '@components/index'
import {
  IconChevronDoubleLeft,
  IconChevronDoubleRight,
} from '@components/shared/icons'
import { useDepartmentTest } from '@hooks/tst/departmentTest/useDepartmentTest'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '부서 검사종목'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const {
    deptItemHook,
    pendItemHook,
    formik,
    mapDbToCheckbox,
    mapCheckboxToDb,
    selectedItem,
    setSelectedItem,
    handleItemRegister,
    handleItemDelete,
    checkedDeptItem,
    setCheckedDeptItem,
    checkedPendItem,
    setCheckedPendItem,
    largeCateOptions,
    emptyMessage,
    deptColumns,
    pendColumns,
    deptOptions,
  } = useDepartmentTest()

  // 지정 검사종목 keyword 검색 (검색 조건 변경이므로 선택 상태 초기화)
  const handleDeptKeywordSearch = () => {
    deptItemHook.searchKeyword()
    setCheckedDeptItem([])
    setSelectedItem(null)
  }

  // 미지정 검사종목 keyword 검색
  const handlePendKeywordSearch = () => {
    pendItemHook.searchKeyword()
    setCheckedPendItem([])
  }

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <div className='grid grid-cols-[60%_72px_1fr] gap-4'>
            <TwGridBox>
              <Form>
                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField label='검사부서'>
                    <FormSelect
                      name='deptCd'
                      value={deptItemHook.searchParam.deptCd ?? ''}
                      options={deptOptions}
                      optionLabel='label'
                      optionValue='value'
                      onChange={e => {
                        const deptCd = e.target.value

                        // 부서 변경 시 keyword 검색 조건은 무효화 (유전자 탭과 동일 동작)
                        deptItemHook.setSearchParams({
                          ...deptItemHook.searchParam,
                          deptCd,
                          keyword: undefined,
                        })
                        pendItemHook.setSearchParams({
                          ...pendItemHook.searchParam,
                          deptCd,
                          keyword: undefined,
                        })
                        deptItemHook.clearKeyword()
                        pendItemHook.clearKeyword()

                        // 검색 조건 중 부서 변경 시 select 전부 초기화
                        setCheckedDeptItem([])
                        setCheckedPendItem([])
                        setSelectedItem(null)
                      }}
                    />
                  </FormField>
                  <FormField label='검사분류'>
                    <FormSelect
                      name='tstLargeCateCd'
                      value={deptItemHook.searchParam.tstLargeCateCd ?? ''}
                      options={largeCateOptions}
                      optionLabel='label'
                      optionValue='value'
                      onChange={e => {
                        deptItemHook.setSearchParams({
                          ...deptItemHook.searchParam,
                          tstLargeCateCd: e.target.value,
                          tstMediumCateCd: undefined, // 대분류 바뀌면 중분류 초기화
                        })
                        deptItemHook.setSelectedLargeCd(e.target.value)

                        // 지정 검색 조건 변경 시 지정 select 초기화
                        setCheckedDeptItem([])
                        setSelectedItem(null)
                      }}
                      defaultValue=''
                      defaultOption
                    />
                    <FormSelect
                      name='tstMediumCateCd'
                      value={deptItemHook.searchParam.tstMediumCateCd ?? ''}
                      options={deptItemHook.mediumOptions}
                      optionLabel='label'
                      optionValue='value'
                      onChange={e => {
                        deptItemHook.setSearchParams({
                          ...deptItemHook.searchParam,
                          tstMediumCateCd: e.target.value,
                        })

                        // 지정 검색 조건 변경 시 지정 select 초기화
                        setCheckedDeptItem([])
                        setSelectedItem(null)
                      }}
                      defaultValue=''
                      defaultOption
                    />
                  </FormField>
                </FormRow>
                <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                  <FormField label='검사코드/검사명'>
                    <FormInput
                      value={deptItemHook.keywordInput}
                      onFocus={e => e.target.select()}
                      onChange={e =>
                        deptItemHook.setKeywordInput(e.target.value)
                      }
                      placeholder='검사코드/검사명 입력'
                      enterAction={handleDeptKeywordSearch}
                    />
                    <Button
                      severity='danger'
                      outlined
                      onClick={handleDeptKeywordSearch}
                    >
                      조회
                    </Button>
                  </FormField>
                </FormRow>
              </Form>
              {/* ApiDataTable s */}
              <ApiDataTable
                api={deptTstItmService.getDeptTstItm}
                params={deptItemHook.searchParam}
                columns={deptColumns}
                dataKey='deptTstItemId'
                emptyMessage={emptyMessage}
                scrollHeight='440px'
                selectionMode='multiple'
                selection={checkedDeptItem}
                onSelectionChange={e => setCheckedDeptItem(e.value)}
                title='부서 검사종목'
                isHideTotal
                selectedRowKey={selectedItem?.deptTstItemId}
                selectedRowClassName='bg-green-100'
                onRowClick={e => {
                  formik.resetForm({ values: e.data })
                  setSelectedItem(e.data)
                }}
              />
              {/* ApiDataTable e */}
              <div className='flex justify-end'>
                <FormBtns
                  btnsList={[
                    {
                      key: 'save',
                      action: formik.submitForm,
                      authorities: ['AU_BOM'],
                    },
                  ]}
                />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                  <FormField label='검사코드' required>
                    <FormInput
                      name='tstCd'
                      className='max-w-[150px]'
                      value={formik.values.tstCd}
                      readOnly
                    />
                    <FormInput
                      name='tstNm'
                      value={selectedItem?.tstNm ?? ''}
                      readOnly
                    />
                  </FormField>
                </FormRow>
                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField label='주야구분' required>
                    <FormRadioGroups
                      name='danDivCd'
                      value={formik.values.danDivCd}
                      inputData={[
                        { val: 'D', txt: '주간' },
                        { val: 'N', txt: '야간' },
                        { val: 'A', txt: '주야' },
                      ]}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='검사소요' required>
                    <FormInput
                      name='tstTatday'
                      value={String(formik.values.tstTatday ?? '')}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                </FormRow>
                <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                  <FormField label='검사요일' required>
                    <FormCheckboxGroups
                      name='tstDayweek'
                      value={mapDbToCheckbox(formik.values.tstDayweek)}
                      inputData={[
                        { val: '1', txt: '월' },
                        { val: '2', txt: '화' },
                        { val: '3', txt: '수' },
                        { val: '4', txt: '목' },
                        { val: '5', txt: '금' },
                        { val: '6', txt: '토' },
                        { val: '7', txt: '일' },
                      ]}
                      onChange={e => {
                        const converted = mapCheckboxToDb(e.value)
                        formik.setFieldValue('tstDayweek', converted)
                      }}
                    />
                  </FormField>
                  <FormField label='비고'>
                    <FormTextarea
                      name='deptTstDesc'
                      rows={3}
                      value={formik.values.deptTstDesc ?? ''}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                </FormRow>
              </Form>
            </TwGridBox>
            <div className='flex flex-col items-center justify-center gap-[8px]'>
              <Button
                severity='info'
                outlined
                onClick={async () => {
                  await handleItemRegister()
                  setCheckedPendItem([])
                }}
              >
                <IconChevronDoubleLeft />
                추가
              </Button>
              <Button
                severity='info'
                outlined
                onClick={async () => {
                  await handleItemDelete()
                  setCheckedDeptItem([])
                }}
              >
                삭제
                <IconChevronDoubleRight />
              </Button>
            </div>
            <TwGridBox>
              <Form>
                <FormRow dlClass='grid-cols-[25%_75%]' rowType='custom'>
                  <FormField label='검사분류'>
                    <FormSelect
                      name='pendTstLargeCateCd'
                      value={pendItemHook.searchParam.tstLargeCateCd ?? ''}
                      options={largeCateOptions}
                      optionLabel='label'
                      optionValue='value'
                      onChange={e => {
                        pendItemHook.setSearchParams({
                          ...pendItemHook.searchParam,
                          tstLargeCateCd: e.target.value,
                          tstMediumCateCd: undefined, // 대분류 바뀌면 중분류 초기화
                        })
                        pendItemHook.setSelectedLargeCd(e.target.value)

                        // 미지정 검색 조건 변경 시 미지정 select 초기화
                        setCheckedPendItem([])
                      }}
                      defaultValue=''
                      defaultOption
                    />
                    <FormSelect
                      name='pendTstMediumCateCd'
                      value={pendItemHook.searchParam.tstMediumCateCd ?? ''}
                      options={pendItemHook.mediumOptions}
                      optionLabel='label'
                      optionValue='value'
                      onChange={e => {
                        pendItemHook.setSearchParams({
                          ...pendItemHook.searchParam,
                          tstMediumCateCd: e.target.value,
                        })

                        // 미지정 검색 조건 변경 시 미지정 select 초기화
                        setCheckedPendItem([])
                      }}
                      defaultValue=''
                      defaultOption
                    />
                  </FormField>
                </FormRow>
                <FormRow dlClass='grid-cols-[25%_75%]' rowType='custom'>
                  <FormField label='검사코드/검사명'>
                    <FormInput
                      value={pendItemHook.keywordInput}
                      onFocus={e => e.target.select()}
                      onChange={e =>
                        pendItemHook.setKeywordInput(e.target.value)
                      }
                      placeholder='검사코드/검사명 입력'
                      enterAction={handlePendKeywordSearch}
                    />
                    <Button
                      severity='danger'
                      outlined
                      onClick={handlePendKeywordSearch}
                    >
                      조회
                    </Button>
                  </FormField>
                </FormRow>
              </Form>
              {/* ApiDataTable s */}
              <ApiDataTable
                api={deptTstItmService.getItems}
                columns={pendColumns}
                dataKey='tstCd'
                emptyMessage={emptyMessage}
                params={pendItemHook.searchParam}
                scrollHeight='660px'
                selectionMode='multiple'
                selection={checkedPendItem}
                onSelectionChange={e => setCheckedPendItem(e.value)}
                title='미지정 검사종목'
                isHideTotal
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
