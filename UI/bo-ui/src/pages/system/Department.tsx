// ID - COMM_DEPT
import { ApiDataTableSWR } from '@/components'
import { DepartmentTreeNode } from '@/core/dto/system/department.dto'
import { useDepartmentManagement } from '@/hooks/system/department/useDepartmentManagement'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormText,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import ApiTreeV2 from '@components/shared/tree/ApiTreeV2'
import { DateFormat, formatTime } from '@utils/shared/date.utils'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import React from 'react'

function Page() {
  const {
    pageTitle,
    selectedDepartment,
    departmentUserParams,
    values,
    dtColumns,
    btnsList,
    DepartmentDetailDlg,
    departmentService,
    convertToTreeObj,
    handleChange,
    submitForm,
    selectDepartment,
    handleTreeLoaded,
    handleAddDepartment,
    handleInitializeSearch,
    refreshKey,
    selectedUser,
    handleUserSelect,
    handleUsersLoaded,
    getSystemCodeName,
    getUseYnLabel,
  } = useDepartmentManagement()

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        {/*<TwPgContentInner>
           SearchForm s 
          <Form>
            <FormRow rowType='half'>
              <FormField label='검색어'>
                <div className='min-w-[130px]'>
                  <FormSelect
                    value={values.firstName}
                    onChange={handleChange}
                  />
                </div>
                <FormInput />
              </FormField>
              <FormField label='퇴사여부'>
                <FormSelect />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            initialize={handleInitializeSearch}
            submitForm={submitForm}
          />
           SearchForm e 
        </TwPgContentInner>

        <TwDivLine />*/}

        <TwPgContentInner>
          <div className='w-full gap-x-8 md:grid md:grid-cols-[400px_minmax(300px,1fr)]'>
            {/* treeArea s */}
            <div className='flex h-full flex-col space-y-4'>
              <div className='flex h-[28px] w-full items-end justify-between'>
                <div className='flex gap-4'>
                  <PageSubTitle>조직도</PageSubTitle>
                </div>
                <FormBtns btnsList={btnsList} />
              </div>
              {/*<div className='flex-1'>*/}
              <ApiTreeV2<undefined, DepartmentTreeNode>
                api={departmentService.getDepartmentTree}
                converter={convertToTreeObj}
                params={undefined}
                refreshTrigger={refreshKey}
                selectionMode='single'
                className='max-h-[600px]'
                onNodeClick={selectDepartment}
                onSuccess={handleTreeLoaded}
                selectedNodeKey={selectedDepartment?.deptCd}
              />
            </div>
            {/* treeArea e */}
            <div>
              <div className='sticky top-[68px] space-y-4'>
                {/*<div className='space-y-4'>*/}
                {/*  /!* SearchForm s *!/*/}
                {/*  <Form>*/}
                {/*    <FormRow*/}
                {/*      dlClass='grid grid-cols-[15%_35%_15%_35%]'*/}
                {/*      rowType='custom'*/}
                {/*    >*/}
                {/*      <FormField label='검색어'>*/}
                {/*        <div className='min-w-[130px]'>*/}
                {/*          <FormSelect />*/}
                {/*        </div>*/}
                {/*        <FormInput />*/}
                {/*      </FormField>*/}
                {/*      <FormField label='퇴사여부'>*/}
                {/*        <FormSelect />*/}
                {/*      </FormField>*/}
                {/*    </FormRow>*/}
                {/*  </Form>*/}

                {/*  <SearchFormBtns />*/}
                {/*  /!* SearchForm e *!/*/}
                {/*</div>*/}
                {/*<div className='h-[1px] w-full bg-grid-brd' />*/}
                <div className='flex gap-8'>
                  <div className='min-w-[280px] flex-1 overflow-y-auto'>
                    {/* ApiDataTable s */}
                    <ApiDataTableSWR
                      allowApiCall={!!departmentUserParams}
                      api={departmentService.getUsersByDepartmentId}
                      columns={dtColumns}
                      dataKey='userId'
                      emptyMessage={customEmptyMessage()}
                      params={departmentUserParams}
                      rows={15}
                      selectionMode='single'
                      title={selectedDepartment?.deptNm || '부서 사용자'}
                      isPaginator
                      scrollable
                      selection={selectedUser}
                      onSelectionChange={handleUserSelect}
                      onValueChange={handleUsersLoaded}
                      metaKeySelection={false}
                    />
                    {/* ApiDataTable e */}
                  </div>

                  {/* formArea s */}
                  <div className='w-[600px] space-y-4 md:mt-[38px]'>
                    <Form>
                      <FormRow
                        dlClass='grid-cols-[20%_30%_20%_30%]'
                        rowType='custom'
                      >
                        <FormField label='사용자명'>
                          <FormText>{selectedUser?.userNm}</FormText>
                        </FormField>
                        <FormField label='직원구분'>
                          <FormText>
                            {getSystemCodeName('ED', selectedUser?.emplDivCd)}
                          </FormText>
                        </FormField>
                        <FormField label='부서명'>
                          <FormText>{selectedUser?.dept?.deptNm}</FormText>
                        </FormField>
                        <FormField label='직책'>
                          <FormText>
                            {getSystemCodeName('JP', selectedUser?.jbpoCd)}
                          </FormText>
                        </FormField>
                        <FormField label='사용자 아이디'>
                          <FormText>{selectedUser?.userId}</FormText>
                        </FormField>
                        <FormField label='이메일'>
                          <FormText>{selectedUser?.emailAddr}</FormText>
                        </FormField>
                        <FormField label='업무용 휴대폰'>
                          <FormText>{selectedUser?.bzMoblPhno}</FormText>
                        </FormField>
                        <FormField label='휴대폰 번호'>
                          <FormText>{selectedUser?.moblPhno}</FormText>
                        </FormField>
                        <FormField label='사무실 전화번호'>
                          <FormText>{selectedUser?.offcTelNo}</FormText>
                        </FormField>
                        <FormField label='내선 번호'>
                          <FormText>{selectedUser?.offcExtnTelNo}</FormText>
                        </FormField>
                      </FormRow>
                    </Form>

                    <Form>
                      <FormRow
                        dlClass='grid-cols-[20%_30%_20%_30%]'
                        rowType='custom'
                      >
                        <FormField label='사용 여부'>
                          <FormText>
                            {getUseYnLabel(selectedUser?.useYn)}
                          </FormText>
                        </FormField>
                        <FormField label='상태'>
                          <FormText>
                            {getSystemCodeName('ES', selectedUser?.userStat)}
                          </FormText>
                        </FormField>
                        <FormField label='입사일'>
                          <FormText>
                            {formatTime(
                              selectedUser?.ecnyDt,
                              DateFormat.DISPLAY_DATE,
                              '-'
                            )}
                          </FormText>
                        </FormField>
                        <FormField label='퇴사일'>
                          <FormText>
                            {formatTime(
                              selectedUser?.lcnyDt,
                              DateFormat.DISPLAY_DATE,
                              '-'
                            )}
                          </FormText>
                        </FormField>
                      </FormRow>
                    </Form>
                  </div>
                  {/* formArea e */}
                </div>
              </div>
            </div>
          </div>
          {/*</div>*/}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
