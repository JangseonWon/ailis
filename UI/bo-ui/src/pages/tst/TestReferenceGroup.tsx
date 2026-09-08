// ID -
import testReferenceGroupService from '@/core/services/tst/testReferenceGroup.service'
import tstReferenceService from '@/core/services/tst/tstReference.service'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import FormNumberInput from '@components/shared/form/FormNumberInput'
import {
  IconChevronDoubleLeft,
  IconChevronDoubleRight,
} from '@components/shared/icons'
import { useTestReferenceGroup } from '@hooks/tst/testReferenceGroup/useTestReferenceGroup'
import { tempDtData } from '@pages/temp/temp.constants'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { Button } from 'primereact/button'
import { ColumnProps } from 'primereact/column'

import React, { useCallback, useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '검사 참조그룹'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const {
    dtColumns,
    dtColumns2,
    dtColumns3,
    apiParams,
    referenceOptions,
    searchValues,
    searchParam,
    setSearchParams,
    formik,
    saveType,
    selectedGroup,
    setSelectedGroup,
    selectedGroupItem,
    setSelectedGroupItem,
    selectedItem,
    setSelectedItem,
    groupItems,
    handleSelectedRow,
    handleRegister,
    handleDelete,
    handleRegisterGroupItem,
    handleDeleteGroupItem,
  } = useTestReferenceGroup()

  const emptyMessage = useCallback(() => customEmptyMessageThin(), [])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent>
        <TwPgContentInner>
          <div className='grid grid-cols-[50%_1fr] gap-8'>
            <TwGridBox>
              {/* ApiDataTable s */}
              <ApiDataTable
                api={testReferenceGroupService.getGroups}
                columns={dtColumns}
                dataKey='refGroupCd'
                emptyMessage={emptyMessage}
                scrollHeight='430px'
                scrollable
                selectionMode='single'
                selection={selectedGroup}
                onSelectionChange={e => {
                  handleSelectedRow(e)
                }}
                params={apiParams}
                topBtns={[
                  { key: 'add', action: handleRegister, authorities: ['AU_BOM'] },
                  { key: 'del', action: handleDelete, authorities: ['AU_BOM'] },
                ]}
                isHideTotal
              />
              {/* ApiDataTable e */}
              <div className='flex justify-end'>
                <FormBtns
                  btnsList={[{ key: 'save', action: formik.submitForm, authorities: ['AU_BOM'] }]}
                />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[15%_35%_15%_35%]' rowType='custom'>
                  <FormField
                    label='그룹코드'
                    error={
                      formik.touched.refGroupCd && formik.errors.refGroupCd
                    }
                    required
                  >
                    <FormInput
                      name='refGroupCd'
                      value={formik.values.refGroupCd}
                      onChange={formik.handleChange}
                      disabled={saveType === 'edit'}
                    />
                  </FormField>
                  <FormField label='정렬순서'>
                    <FormNumberInput
                      name='sortOrder'
                      value={formik.values.sortOrder}
                      onChange={formik.handleChange}
                      tooltipText='숫자만 입력하세요.'
                    />
                  </FormField>
                </FormRow>
                <FormRow dlClass='grid-cols-[15%_85%]' rowType='custom'>
                  <FormField
                    label='그룹명(한글)'
                    error={formik.touched.refNm && formik.errors.refNm}
                    required
                  >
                    <FormInput
                      name='refNm'
                      value={formik.values.refNm}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField
                    label='그룹명(영문)'
                    error={formik.touched.refEngNm && formik.errors.refEngNm}
                    required
                  >
                    <FormInput
                      name='refEngNm'
                      value={formik.values.refEngNm}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='약어(한글)'>
                    <FormInput
                      name='refAbbrNm'
                      value={formik.values.refAbbrNm}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='약어(영문)'>
                    <FormInput
                      name='refEngAbbrNm'
                      value={formik.values.refEngAbbrNm}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                </FormRow>
              </Form>
            </TwGridBox>
            <div className='grid grid-cols-[1fr_72px_1fr] gap-4'>
              <TwGridBox>
                {/* ApiDataTable s */}
                <ApiDataTable
                  apiData={groupItems}
                  columns={dtColumns2}
                  dataKey='refCd'
                  emptyMessage={customEmptyMessageThin()}
                  scrollHeight='720px'
                  selectionMode='single'
                  selection={selectedGroupItem}
                  onSelectionChange={e => setSelectedGroupItem(e.value)}
                  title='검사 참조그룹 항목'
                  isHideTotal
                />
                {/* ApiDataTable e */}
              </TwGridBox>

              <div className='flex flex-col items-center justify-center gap-[8px]'>
                <Button
                  severity='info'
                  onClick={handleRegisterGroupItem}
                  outlined
                >
                  <IconChevronDoubleLeft />
                  추가
                </Button>
                <Button
                  severity='info'
                  onClick={handleDeleteGroupItem}
                  outlined
                >
                  삭제
                  <IconChevronDoubleRight />
                </Button>
              </div>
              <TwGridBox>
                <Form>
                  <FormRow dlClass='grid-cols-[40%_60%]' rowType='custom'>
                    <FormField label='참조분류'>
                      <FormSelect
                        name='refCateCd'
                        value={searchValues.refCateCd}
                        onChange={e => {
                          setSelectedItem(null)
                          setSearchParams({
                            ...searchParam,
                            refCateCd: e.target.value,
                          })
                        }}
                        options={referenceOptions}
                        defaultOption
                        defaultValue={''}
                        optionLabel='label'
                        optionValue='value'
                      />
                    </FormField>
                  </FormRow>
                </Form>
                {/* ApiDataTable s */}
                <ApiDataTable
                  api={testReferenceGroupService.getReferenceByRefGroupCd}
                  columns={dtColumns3}
                  dataKey='refCd'
                  emptyMessage={customEmptyMessageThin()}
                  params={searchParam}
                  scrollHeight='720px'
                  selectionMode='single'
                  selection={selectedItem}
                  onSelectionChange={e => setSelectedItem(e.value)}
                  title='검사 참조항목'
                  isHideTotal
                />
                {/* ApiDataTable e */}
              </TwGridBox>
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
