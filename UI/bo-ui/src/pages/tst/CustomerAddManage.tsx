// ID - RECP_COSTOM_REG_VIEW
import testRequestService from '@/core/services/tst/testRequest.service'
import {
  ApiDataTable,
  ApiDataTableSWR,
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { useCustomerAddManage } from '@hooks/tst/useCustomerAddManage'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const {
    values,
    handleChange,
    submitForm,
    searchParam,
    handleReset,
    salesOfficeOptions,
    isSingleOffice,
    directAcctNmDisplay,
    directAcctNmAutoCompleteHandleChange,
    retrustCustDisplay,
    retrustCustAutoCompleteHandleChange,
    creatorDisplay,
    creatorAutoCompleteHandleChange,
    sltmOptions,
    salsPicDisplay,
    salsPicAutoCompleteHandleChange,
    patientListColumns,
    additionalItemsColumns,
    selectedPatient,
    setSelectedPatient,
    additionalItemsParams,
    getAdditionalItems,
    topBtns,
    additionalItemsDisplayData,
  } = useCustomerAddManage()

  const pageTitle = '추가등록정보관리'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  useEffect(() => {
    if (additionalItemsParams) {
      getAdditionalItems(additionalItemsParams)
    }
  }, [additionalItemsParams, getAdditionalItems])

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='의뢰일자'>
                <FormDate
                  name='startTstReqDt'
                  value={
                    values.startTstReqDt ? new Date(values.startTstReqDt) : null
                  }
                  onChange={handleChange}
                />
                ~
                <FormDate
                  name='endTstReqDt'
                  value={
                    values.endTstReqDt ? new Date(values.endTstReqDt) : null
                  }
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='의뢰번호'>
                <FormInput
                  name='startTstReqNo'
                  value={values.startTstReqNo?.toString() ?? ''}
                  onChange={handleChange}
                />
                ~
                <FormInput
                  name='endTstReqNo'
                  value={values.endTstReqNo?.toString() ?? ''}
                  onChange={handleChange}
                />
              </FormField>
            </FormRow>
            <FormRow rowType='quarter'>
              <FormField label='직접거래처'>
                <FormAutoInput
                  name='directAcctNm'
                  value={directAcctNmDisplay}
                  onChange={directAcctNmAutoCompleteHandleChange}
                  apiService={
                    testRequestService.getDirectAcctCdNmAutoCompleteList
                  }
                  searchParamKey='directAcctCdNm'
                  displayField='directAcctNm'
                  itemTemplate={item =>
                    `${item.directAcctCd} - ${item.directAcctNm}`
                  }
                  placeholder='직접거래처코드/명'
                />
              </FormField>
              <FormField label='재수탁거래처'>
                <FormAutoInput
                  name='custCds'
                  value={retrustCustDisplay}
                  onChange={retrustCustAutoCompleteHandleChange}
                  apiService={testRequestService.getCustCdNmAutoCompleteList}
                  searchParamKey='custCdNm'
                  displayField='custNm'
                  itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                  placeholder='고객코드 또는 고객명 입력'
                />
              </FormField>
              <FormField label='수진자명'>
                <FormInput
                  name='patNm'
                  value={values.patNm || ''}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='영업소'>
                <FormSelect
                  name='deptCd'
                  value={values.deptCd}
                  onChange={handleChange}
                  options={salesOfficeOptions}
                  optionLabel='label'
                  optionValue='value'
                  disabled={isSingleOffice}
                />
              </FormField>
              <FormField label='영업팀'>
                <FormSelect
                  name='salsTeamCd'
                  value={values.salsTeamCd}
                  onChange={handleChange}
                  options={sltmOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
              <FormField label='영업담당자'>
                <FormAutoInput
                  name='empUserIdNm'
                  value={salsPicDisplay}
                  onChange={salsPicAutoCompleteHandleChange}
                  apiService={testRequestService.getSalsPicAutoCompleteList}
                  searchParamKey='empUserIdNm'
                  displayField='empUserNm'
                  itemTemplate={item => `${item.empUserId} - ${item.empUserNm}`}
                />
              </FormField>
              <FormField label='등록자'>
                <FormAutoInput
                  name='creatorIdNm'
                  value={creatorDisplay}
                  onChange={creatorAutoCompleteHandleChange}
                  apiService={testRequestService.getCreatorAutoCompleteList}
                  searchParamKey='creatorIdNm'
                  displayField='userNm'
                  itemTemplate={item => `${item.userId} - ${item.userNm}`}
                />
              </FormField>
              <FormField label='차트번호'>
                <FormInput
                  name='hospChartNo'
                  value={values.hospChartNo || ''}
                  onChange={handleChange}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns submitForm={submitForm} initialize={handleReset} />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[75%_1fr] gap-8'>
            <TwGridBox>
              {/* ApiDataTable s */}
              <ApiDataTableSWR
                api={testRequestService.getTestRequestPatients}
                params={searchParam}
                columns={patientListColumns}
                emptyMessage={customEmptyMessageThin()}
                title='수진자목록'
                isPaginator
                rows={15}
                dataKey='patientId'
                onRowClick={e => setSelectedPatient(e.data)}
                selectionMode='single'
                selection={selectedPatient}
                onSelectionChange={e => setSelectedPatient(e.value)}
              />
              {/* ApiDataTable e */}
            </TwGridBox>
            <TwGridBox>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={additionalItemsDisplayData}
                columns={additionalItemsColumns}
                emptyMessage={customEmptyMessageThin()}
                title='추가항목'
                topBtns={topBtns}
                buttonType={'datatable'}
                isHideTotal
                editMode='cell'
                dataKey='uniqueKey'
                selectionMode='multiple'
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
