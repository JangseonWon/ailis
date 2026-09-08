import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@/components'
import chargeService from '@/core/services/customer/charge.service'
import { useChargeManagement } from '@/hooks/customer/charge/useChargeManagement'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import React from 'react'
import { customEmptyMessageThin } from '@/components/shared/datatable/customTemplate'
import { TwDivLine, TwPgContentInner } from '@/utils/tw-list-guide'
import { useMemo } from 'react'

function Page() {
  const {
    pageTitle,
    searchParam,
    values,
    dtColumns,
    salesOfficeOptions,
    approvalStatusOptions,
    selectedCharge,
    custCdNmDisplay,
    empUserIdNmDisplay,
    tstCdNmDisplay,
    handleChange,
    custCdNmAutoCompleteHandleChange,
    empUserIdNmAutoCompleteHandleChange,
    tstCdNmAutoCompleteHandleChange,
    handleAddClick,
    handleEditClick,
    handleExcelDownload,
    handleInitializeSearch,
    submitForm,
    setSelectedCharge,
    setRefreshTable,
    selectedRowId,
    handleRowClick,
  } = useChargeManagement()
  useDialog(DialogType.ChargeDetailDlg)
  const ChargeUploadDlg = useDialog(DialogType.ChargeUploadDlg)

  // params 메모이제이션 - row 클릭 시 불필요한 API 재호출 방지
  const tableParams = useMemo(
    () => ({ ...searchParam, isExcel: false }),
    [searchParam]
  )

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='quarter'>
              <FormField label='영업소'>
                <FormSelect
                  name='bzoffiCd'
                  value={values.bzoffiCd}
                  onChange={handleChange}
                  options={salesOfficeOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
              <FormField label='고객코드/명'>
                <FormAutoInput
                  name='custCdNm'
                  value={custCdNmDisplay}
                  onChange={custCdNmAutoCompleteHandleChange}
                  apiService={chargeService.getCustCdNmAutoCompleteList}
                  searchParamKey='custCdNm'
                  displayField='custNm'
                  itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                  placeholder='고객코드 또는 고객명 입력'
                />
              </FormField>
              <FormField label='검사코드/명'>
                <FormAutoInput
                  name='tstCd'
                  value={tstCdNmDisplay}
                  onChange={tstCdNmAutoCompleteHandleChange}
                  apiService={chargeService.getTstCdAutoCompleteList}
                  searchParamKey='keyword'
                  displayField='tstNm'
                  itemTemplate={item => `${item.tstCd} - ${item.tstNm}`}
                  placeholder='검사코드 또는 검사명 입력'
                />
              </FormField>
              <FormField label='승인상태'>
                <FormSelect
                  name='lastApprStatCd'
                  value={values.lastApprStatCd}
                  onChange={handleChange}
                  options={approvalStatusOptions}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
            </FormRow>
            <FormRow
              dlClass='grid grid-cols-[10%_40%_10%_15%_10%_15%]'
              rowType='custom'
            >
              <FormField label='일자'>
                <FormDate
                  name='startDt'
                  value={values.startDt ? new Date(values.startDt) : null}
                  onChange={e =>
                    handleChange({
                      target: { name: 'startDt', value: e.value },
                    })
                  }
                />
                ~
                <FormDate
                  name='endDt'
                  value={values.endDt ? new Date(values.endDt) : null}
                  onChange={e =>
                    handleChange({ target: { name: 'endDt', value: e.value } })
                  }
                />
                <FormRadioGroups
                  name='dateSearchType'
                  value={values.dateSearchType}
                  onChange={handleChange}
                  inputData={[
                    { val: 'start', txt: '시작일' },
                    { val: 'end', txt: '종료일' },
                  ]}
                />
              </FormField>
              <FormField label='담당사원'>
                <FormAutoInput
                  name='empUserIdNm'
                  value={empUserIdNmDisplay}
                  onChange={empUserIdNmAutoCompleteHandleChange}
                  apiService={chargeService.getSalsPicAutoCompleteList}
                  searchParamKey='empUserIdNm'
                  displayField='empUserNm'
                  itemTemplate={item => `${item.empUserId} - ${item.empUserNm}`}
                  placeholder='담당사원 아이디 또는 이름 입력'
                />
              </FormField>
              <FormField label='조회기준'>
                <FormRadioGroups
                  name='includeHistory'
                  value={values.includeHistory}
                  onChange={handleChange}
                  inputData={[
                    { val: false, txt: '이력제외' },
                    { val: true, txt: '이력포함' },
                  ]}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            initialize={handleInitializeSearch}
            submitForm={submitForm}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            api={chargeService.getChargePage}
            columns={dtColumns}
            dataKey='custChargeId'
            emptyMessage={customEmptyMessageThin()}
            params={tableParams}
            selectionMode='single'
            topBtns={[
              { key: 'add', action: handleAddClick, authorities: ['AU_CSM'] },
              {
                key: 'add',
                txt: '엑셀일괄등록',
                action: () => ChargeUploadDlg.openDialog(),
                authorities: ['AU_CSM'],
              },
              { key: 'edit', action: handleEditClick, authorities: ['AU_CSM'] },
              {
                key: 'excel',
                action: handleExcelDownload,
                txt: '엑셀 다운로드',
                authorities: ['AU_CSM'],
              },
            ]}
            selection={selectedCharge}
            onSelectionChange={e => setSelectedCharge(e.value)}
            onRowClick={handleRowClick}
            selectedRowKey={selectedRowId}
            selectedRowClassName='bg-green-100'
            isPaginator
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
