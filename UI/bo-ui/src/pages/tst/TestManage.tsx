// ID - RECP_PRCE_CHGE_REG
import { AmtChangeResponse } from '@/core/dto/tst/amtChange.dto'
import amtChangeService from '@/core/services/tst/amtChange.service'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
  StateToggleBtn,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useSystemCode } from '@hooks/shared/useSystemCode'
import { useAmtChangeManagement } from '@hooks/tst/useAmtChangeManagement'
import {
  TwDivLine,
  TwPgContentInner,
  TwSearchConditionToggleWrap,
} from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import { useMemo } from 'react'

function Page() {
  // 다이얼로그
  const TestDetailDlg = useDialog(DialogType.TestDetailDlg)

  // 검색 관리 훅
  const {
    pageTitle,
    searchParam,
    values,
    handleChange,
    submitForm,
    handleInitializeSearch,
    // 검색조건 펼치기/접기
    isAccrdToggle,
    setIsAccrdToggle,
    directCdNmDisplay,
    directCdNmAutoCompleteHandleChange,
    custCdNmDisplay,
    custCdNmAutoCompleteHandleChange,
    tstCdNmDisplay,
    tstCdNmAutoCompleteHandleChange,
    creatorIdNmDisplay,
    creatorIdNmAutoCompleteHandleChange,
    patientNmDisplay,
    patientNmAutoCompleteHandleChange,
    // 사유코드 대분류
    reasonLevel1Cd,
    handleReasonLevel1Change,
    // 검사항목 대분류/중분류
    largeOptions,
    mediumOptions,
    handleTstLargeCateCdChange,
    handleTstMediumCateCdChange,
    // 검사부서
    deptOptions,
    handleDeptCdChange,
    // 선택된 행 상태
    selectedRow,
    setSelectedRow,
    selectedRowId,
    handleRowClick,
    // 목록 강제 갱신
    refreshList,
    // 승인 관련
    handleOpenApproveDialog,
    // 수정/삭제 관련
    isSuperDeleteRole,
    handleOpenEditDialog,
    handleDelete,
    // 승인이력 관련
    handleHistoryClick,
  } = useAmtChangeManagement()

  // 공통코드
  const systemCodeArgs = useMemo(() => ['LAST', 'CCRS'], [])
  const { useCodeOptions, systemCodes } = useSystemCode(systemCodeArgs)
  const lastCodeOptions = useCodeOptions('LAST')
  const apprStatOptions = useMemo(
    () => [{ label: '전체', value: '' }, ...lastCodeOptions],
    [lastCodeOptions]
  )

  // 사유코드 대분류 (depth=1)
  const reasonLevel1Options = useMemo(() => {
    const codes = systemCodes['CCRS'] || []
    const level1 = codes
      .filter(code => code.depth === 1)
      .sort((a, b) => a.sortOrder - b.sortOrder)
      .map(code => ({ label: code.cdNm, value: code.cd }))
    return [{ label: '전체', value: '' }, ...level1]
  }, [systemCodes])

  // 사유코드 상세 (depth=2, upCd=reasonLevel1Cd)
  const reasonLevel2Options = useMemo(() => {
    if (!reasonLevel1Cd) return [{ label: '전체', value: '' }]
    const codes = systemCodes['CCRS'] || []
    const level2 = codes
      .filter(code => code.depth === 2 && code.upCd === reasonLevel1Cd)
      .sort((a, b) => a.sortOrder - b.sortOrder)
      .map(code => ({ label: code.cdNm, value: code.cd }))
    return [{ label: '전체', value: '' }, ...level2]
  }, [systemCodes, reasonLevel1Cd])

  // 금액 포맷팅 함수
  const formatCurrency = (value: number | null | undefined) => {
    if (value === null || value === undefined) return ''
    return value.toLocaleString('ko-KR')
  }

  const dtColumns: ColumnProps[] = [
    {
      header: '승인상태',
      field: 'lastApprStatNm',
      style: { width: '80px' },
    },
    {
      header: '의뢰일자',
      field: 'tstReqDt',
      style: { width: '100px' },
    },
    {
      header: '의뢰번호',
      field: 'tstReqNo',
      style: { width: '90px' },
    },
    {
      header: '고객코드',
      field: 'custCd',
      style: { width: '100px' },
    },
    {
      header: '고객명',
      field: 'custNm',
      style: { width: '120px' },
    },
    {
      header: '직접거래처',
      field: 'directCustNm',
      style: { width: '120px' },
    },
    {
      header: '수진자',
      field: 'patientNm',
      style: { width: '100px' },
    },
    {
      header: '검사코드',
      field: 'tstCd',
      style: { width: '100px' },
    },
    {
      header: '검사명',
      field: 'tstNm',
      style: { width: '150px' },
    },
    {
      header: '기준수가',
      field: 'stndPrice',
      style: { width: '100px', textAlign: 'right' },
      body: (rowData: AmtChangeResponse) => formatCurrency(rowData.stndPrice),
    },
    {
      header: '청구수가',
      field: 'demandCharge',
      style: { width: '100px', textAlign: 'right' },
      body: (rowData: AmtChangeResponse) =>
        formatCurrency(rowData.demandCharge),
    },
    {
      header: '공급가액',
      field: 'supval',
      style: { width: '100px', textAlign: 'right' },
      body: (rowData: AmtChangeResponse) => formatCurrency(rowData.supval),
    },
    {
      header: '부가세',
      field: 'addtax',
      style: { width: '80px', textAlign: 'right' },
      body: (rowData: AmtChangeResponse) => formatCurrency(rowData.addtax),
    },
    {
      header: '변경수가',
      field: 'afterChangePrice',
      style: { width: '100px', textAlign: 'right' },
      body: (rowData: AmtChangeResponse) =>
        formatCurrency(rowData.afterChangePrice),
    },
    {
      header: '변경사유',
      field: 'priceChangeNm',
      style: { width: '120px' },
    },
    {
      header: '메모',
      field: 'remark',
      style: { width: '150px' },
    },
    {
      header: '관련의뢰번호',
      field: 'oldTstReqNo',
      style: { width: '100px' },
    },
    {
      header: '관련의뢰일자',
      field: 'oldTstReqDt',
      style: { width: '100px' },
    },
    {
      header: '승인단계',
      field: 'currApproverNm',
      style: { width: '100px' },
    },
    {
      header: '승인일자',
      field: 'apprSubmsDtime',
      style: { width: '140px' },
      body: (rowData: AmtChangeResponse) => {
        if (!rowData.apprSubmsDtime) return ''
        const date = new Date(rowData.apprSubmsDtime)
        return date.toLocaleString('ko-KR')
      },
    },
    {
      header: '등록자',
      field: 'creatorNm',
      style: { width: '100px' },
    },
    {
      header: '등록일시',
      field: 'createDtime',
      style: { width: '140px' },
      body: (rowData: AmtChangeResponse) => {
        if (!rowData.createDtime) return ''
        const date = new Date(rowData.createDtime)
        return date.toLocaleString('ko-KR')
      },
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent className='[zoom:0.92]' type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow
              dlClass='grid grid-cols-[10%_40%_10%_15%_10%_15%]'
              rowType='custom'
            >
              <FormField label='의뢰일자'>
                <FormDate
                  name='startReqDt'
                  value={values.startReqDt ? new Date(values.startReqDt) : null}
                  onChange={handleChange}
                />
                ~
                <FormDate
                  name='endReqDt'
                  value={values.endReqDt ? new Date(values.endReqDt) : null}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='승인상태'>
                <FormSelect
                  name='lastApprStatCd'
                  optionLabel='label'
                  optionValue='value'
                  options={apprStatOptions}
                  value={values.lastApprStatCd || ''}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='조회기준'>
                <FormRadioGroups
                  name='myApproval'
                  value={values.myApproval}
                  onChange={handleChange}
                  inputData={[
                    { val: false, txt: '전체' },
                    { val: true, txt: '내 결재' },
                  ]}
                />
              </FormField>
            </FormRow>
            <FormRow rowType='half'>
              <FormField label='등록일자'>
                <FormDate
                  name='startCreateDt'
                  value={
                    values.startCreateDt ? new Date(values.startCreateDt) : null
                  }
                  onChange={handleChange}
                />
                ~
                <FormDate
                  name='endCreateDt'
                  value={
                    values.endCreateDt ? new Date(values.endCreateDt) : null
                  }
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='의뢰번호'>
                <FormInput
                  name='startReqNo'
                  type='number'
                  value={
                    values.startReqNo === null ? '' : String(values.startReqNo)
                  }
                  onChange={handleChange}
                />
                ~
                <FormInput
                  name='endReqNo'
                  type='number'
                  value={
                    values.endReqNo === null ? '' : String(values.endReqNo)
                  }
                  onChange={handleChange}
                />
              </FormField>
            </FormRow>
            <FormRow rowType='quarter'>
              <FormField label='직접거래처'>
                <FormAutoInput
                  apiService={amtChangeService.getDirectCdNmAutoCompleteList}
                  displayField='directAcctNm'
                  itemTemplate={item =>
                    `${item.directAcctCd} - ${item.directAcctNm}`
                  }
                  name='directCdNm'
                  placeholder='직접거래처 코드 또는 명칭 입력'
                  searchParamKey='directAcctCdNm'
                  value={directCdNmDisplay}
                  onChange={directCdNmAutoCompleteHandleChange}
                />
              </FormField>
              <FormField label='재수탁거래처'>
                <FormAutoInput
                  apiService={amtChangeService.getCustCdNmAutoCompleteList}
                  displayField='custNm'
                  itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                  name='custCdNm'
                  placeholder='재수탁거래처 코드 또는 명칭 입력'
                  searchParamKey='custCdNm'
                  value={custCdNmDisplay}
                  onChange={custCdNmAutoCompleteHandleChange}
                />
              </FormField>
              <FormField label='등록자'>
                <FormAutoInput
                  apiService={amtChangeService.getCreatorAutoCompleteList}
                  displayField='userNm'
                  itemTemplate={item => `${item.userId} - ${item.userNm}`}
                  name='creatorIdNm'
                  placeholder='등록자 검색'
                  searchParamKey='creatorIdNm'
                  value={creatorIdNmDisplay}
                  onChange={creatorIdNmAutoCompleteHandleChange}
                />
              </FormField>
              <FormField label='수진자'>
                <FormAutoInput
                  apiService={amtChangeService.getPatientAutoCompleteList}
                  displayField='patNm'
                  itemTemplate={item => item.patNm}
                  name='patientNm'
                  placeholder='수진자명 검색'
                  searchParamKey='patientNm'
                  value={patientNmDisplay}
                  onChange={patientNmAutoCompleteHandleChange}
                />
              </FormField>
            </FormRow>
            {isAccrdToggle && (
              <>
                <FormRow
                  dlClass='grid-cols-[10%_40%_10%_15%_10%_15%]'
                  rowType='custom'
                >
                  <FormField label='검사코드'>
                    <FormAutoInput
                      apiService={amtChangeService.getTstCdAutoCompleteList}
                      displayField='tstNm'
                      itemTemplate={item => `${item.tstCd} - ${item.tstNm}`}
                      name='tstCd'
                      placeholder='검사코드 또는 검사명 입력'
                      searchParamKey='keyword'
                      value={tstCdNmDisplay}
                      onChange={tstCdNmAutoCompleteHandleChange}
                    />
                  </FormField>
                  <FormField label='사유코드'>
                    <FormSelect
                      name='reasonLevel1Cd'
                      optionLabel='label'
                      optionValue='value'
                      options={reasonLevel1Options}
                      placeholder='대분류 선택'
                      value={reasonLevel1Cd || ''}
                      onChange={handleReasonLevel1Change}
                    />
                  </FormField>
                  <FormField label='세부코드'>
                    <FormSelect
                      disabled={!reasonLevel1Cd}
                      name='priceChangeCd'
                      optionLabel='label'
                      optionValue='value'
                      options={reasonLevel2Options}
                      placeholder='상세코드 선택'
                      value={values.priceChangeCd || ''}
                      onChange={handleChange}
                    />
                  </FormField>
                </FormRow>
                <FormRow rowType='half'>
                  <FormField label='분류'>
                    <FormSelect
                      name='tstLargeCateCd'
                      optionLabel='label'
                      optionValue='value'
                      options={largeOptions}
                      value={values.tstLargeCateCd ?? ''}
                      onChange={handleTstLargeCateCdChange}
                    />
                    <FormSelect
                      disabled={!values.tstLargeCateCd}
                      name='tstMediumCateCd'
                      optionLabel='label'
                      optionValue='value'
                      options={mediumOptions}
                      value={values.tstMediumCateCd ?? ''}
                      onChange={handleTstMediumCateCdChange}
                    />
                  </FormField>
                  <FormField label='검사부서'>
                    <FormSelect
                      name='deptCd'
                      optionLabel='label'
                      optionValue='value'
                      options={deptOptions}
                      value={values.deptCd ?? ''}
                      onChange={handleDeptCdChange}
                    />
                  </FormField>
                </FormRow>
              </>
            )}
          </Form>

          <SearchFormBtns
            initialize={handleInitializeSearch}
            submitForm={submitForm}
          />

          <TwSearchConditionToggleWrap>
            <StateToggleBtn
              handleClick={() => setIsAccrdToggle(prev => !prev)}
              isAccrdToggle={isAccrdToggle}
            />
          </TwSearchConditionToggleWrap>
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            api={amtChangeService.getAmtChangeList}
            columns={dtColumns}
            dataKey='amtChgId'
            emptyMessage={customEmptyMessageThin()}
            params={searchParam}
            selection={selectedRow}
            selectionMode='single'
            selectedRowKey={selectedRowId}
            selectedRowClassName='bg-green-100'
            title='시검/취소 목록'
            topBtns={[
              {
                key: 'add',
                txt: '시검/취소 신청',
                action: () => {
                  TestDetailDlg.openDialog({
                    data: { mode: 'new' },
                    actions: { refresh: refreshList },
                  })
                },
                authorities: ['AU_NCR'],
              },
              {
                key: 'edit',
                txt: '수정',
                action: handleOpenEditDialog,
                disabled:
                  !selectedRow || selectedRow.lastApprStatCd !== 'LAST_T',
                authorities: ['AU_NCR'],
              },
              {
                key: 'save',
                txt: '승인',
                action: handleOpenApproveDialog,
                disabled: !selectedRow?.canApproveThisItem,
                authorities: ['AU_NCR'],
              },
              {
                key: 'del',
                txt: '삭제',
                action: handleDelete,
                disabled: isSuperDeleteRole
                  ? !selectedRow
                  : !selectedRow?.canDeleteThisItem,
              },
              {
                key: 'custom',
                txt: '승인이력',
                action: handleHistoryClick,
                authorities: ['AU_NCR'],
              },
            ]}
            isHideTotal
            isPaginator
            rows={15}
            scrollable
            onRowClick={handleRowClick}
            onSelectionChange={e => setSelectedRow(e.value)}
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
