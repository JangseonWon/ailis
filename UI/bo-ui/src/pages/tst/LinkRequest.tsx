// ID - RECP_IF_REG
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormBtns,
  FormDate,
  FormField,
  FormRadioGroups,
  FormRow,
  FormSelect,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessageThin } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import useDialog from '@hooks/shared/useDialog'
import { useLinkRequest } from '@hooks/tst/useLinkRequest'
import { tempDtData } from '@pages/temp/temp.constants'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { formatDateToYmd, parseYmdToLocalDate } from '@utils/shared/date.utils'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { Column } from 'primereact/column'
import { ColumnGroup } from 'primereact/columngroup'
import { Row } from 'primereact/row'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

const codeNameTemplate =
  (codeField: string, nameField: string) => (item: any) =>
    `${item[codeField]} - ${item[nameField]}`

function Page() {
  const {
    pageTitle,
    linkRequestColumns,
    custMatchColumns,
    rowAdditionalColumns,
    values,
    searchParam,
    checkboxSelection,
    setCheckboxSelection,
    selectedRowId,
    handleChange,
    submitForm,
    handleInitialize,
    handleRowClick,
    handleRegisterRequest,
    handleExcelDownload,
    handleSyncLabsAttrCd,
    isSyncing,
    testRequestService,
    selectedLinkRequestItem,
    apiRequestService,
    rgstOptions,
    directAcctCdNmDisplay,
    directCdNmAutoCompleteHandleChange,
  } = useLinkRequest()

  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const RequestSearchDlg = useDialog(DialogType.RequestSearchDlg)

  const handleDateChange =
    (name: 'startTstReqDt' | 'endTstReqDt') => (e: { value: any }) => {
      handleChange({
        target: {
          name,
          value: formatDateToYmd(e.value),
        },
      })
    }

  const headerGroup = (
    <ColumnGroup>
      <Row>
        <Column colSpan={2} header='고객' headerClassName='!py-[3px]' />
        <Column colSpan={2} header='지놈' headerClassName='!py-[3px]' />
      </Row>
      <Row>
        <Column
          field='custTstCd'
          header='검사코드'
          headerClassName='!py-[3px]'
        />
        <Column field='custTstNm' header='검사명' headerClassName='!py-[3px]' />
        <Column field='tstCd' header='검사코드' headerClassName='!py-[3px]' />
        <Column field='tstNm' header='검사명' headerClassName='!py-[3px]' />
      </Row>
    </ColumnGroup>
  )

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent className='[zoom:0.92]' type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow
              rowType='custom'
              dlClass='md:grid-cols-[33.33%_66.66%] lg:grid-cols-[10%_40%_10%_15%_10%_15%]'
            >
              <FormField label='전송일자'>
                <FormDate
                  name='startTstReqDt'
                  value={parseYmdToLocalDate(values.startTstReqDt)}
                  onChange={handleDateChange('startTstReqDt')}
                />
                ~
                <FormDate
                  name='endTstReqDt'
                  value={parseYmdToLocalDate(values.endTstReqDt)}
                  onChange={handleDateChange('endTstReqDt')}
                />
              </FormField>
              <FormField label='거래처코드'>
                <FormAutoInput
                  name='directAcctCdNm'
                  value={directAcctCdNmDisplay}
                  onChange={directCdNmAutoCompleteHandleChange}
                  apiService={
                    testRequestService.getDirectAcctCdNmAutoCompleteList
                  }
                  displayField='directAcctNm'
                  itemTemplate={codeNameTemplate(
                    'directAcctCd',
                    'directAcctNm'
                  )}
                  placeholder='거래처코드 또는 명칭 입력'
                  searchParamKey='directAcctCdNm'
                />
              </FormField>
              <FormField label='재수탁거래처'>
                <FormAutoInput
                  name='custCdNm'
                  value={values.custCdNm}
                  onChange={e =>
                    handleChange({
                      target: { name: 'custCdNm', value: e.value },
                    })
                  }
                  apiService={testRequestService.getCustCdNmAutoCompleteList}
                  displayField='custNm'
                  itemTemplate={codeNameTemplate('custCd', 'custNm')}
                  placeholder='재수탁거래처 코드 또는 명칭 입력'
                  searchParamKey='custCdNm'
                />
              </FormField>
            </FormRow>
            <FormRow rowType='half'>
              <FormField label='의뢰여부'>
                <FormRadioGroups
                  inputData={[
                    { val: 'true', txt: 'Yes' },
                    { val: 'false', txt: 'No' },
                  ]}
                  name={'isRegistered'}
                  value={String(values.isRegistered)}
                  onChange={handleChange}
                />
              </FormField>
              <FormField label='연동분류'>
                <FormSelect
                  name='rgstCd'
                  value={values.rgstCd || ''}
                  onChange={handleChange}
                  options={rgstOptions || []}
                  optionLabel='label'
                  optionValue='value'
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            submitForm={submitForm}
            initialize={handleInitialize}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <TwGridBox>
            <div className='flex items-end justify-between'>
              <PageSubTitle>연동정보</PageSubTitle>
              <div className='flex items-center gap-[8px]'>
                <FormBtns
                  btnsList={[
                    {
                      key: 'custom',
                      txt: isSyncing ? '동기화 중...' : '변이정보등록Labs',
                      action: handleSyncLabsAttrCd,
                      disabled: isSyncing,
                      severity: 'secondary',
                      authorities: ['AU_RQR'],
                    },
                    {
                      key: 'excel',
                      txt: '다운로드',
                      action: handleExcelDownload,
                      authorities: ['AU_RQR'],
                    },
                  ]}
                />
              </div>
            </div>

            {/* ApiDataTable s */}
            <ApiDataTable
              api={apiRequestService.getApiRequestsList}
              params={searchParam}
              columns={linkRequestColumns}
              emptyMessage={customEmptyMessageThin()}
              selection={checkboxSelection}
              selectionMode='multiple'
              isPaginator
              rows={15}
              isHideTotal
              onRowClick={handleRowClick}
              onSelectionChange={e => setCheckboxSelection(e.value)}
              selectedRowKey={selectedRowId ?? undefined}
              selectedRowClassName='bg-green-100'
              dataKey='apiReqStgId'
              scrollable={false}
            />
            {/* ApiDataTable e */}
          </TwGridBox>

          {/* 고객검사코드매칭 / 병원추가등록정보 — 추후 필요시 복원
          <Splitter>
            <SplitterPanel size={80} minSize={60}>
              <TwGridBox className='w-full pr-4'>
                ...연동정보 테이블...
              </TwGridBox>
            </SplitterPanel>
            <SplitterPanel size={20} minSize={15}>
              <TwGridBox className='w-full pl-4'>
                <ApiDataTable
                  apiData={selectedLinkRequestItem}
                  columns={custMatchColumns}
                  emptyMessage={customEmptyMessageThin()}
                  headerColumnGroup={headerGroup}
                  scrollHeight='310px'
                  title='고객검사코드매칭'
                  isHideTotal
                  tableStyle={{ width: '100%' }}
                  dataKey='custTstCdMpgId'
                />
                <ApiDataTable
                  apiData={tempDtData}
                  columns={rowAdditionalColumns}
                  emptyMessage={customEmptyMessageThin()}
                  scrollHeight='310px'
                  title='병원추가등록정보'
                  isHideTotal
                  tableStyle={{ width: '100%' }}
                />
              </TwGridBox>
            </SplitterPanel>
          </Splitter>
          */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
