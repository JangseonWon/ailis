// ID - CUST_TST_CD_MPG_LIST
import {ApiDataTableSWR} from '@/components'
import {Form, FormAutoInput, FormField, FormInput, FormRow, PageContent, PageTitle, SearchFormBtns,} from '@components/index'
import {customEmptyMessageThin} from '@components/shared/datatable/customTemplate'
import {useTestCode} from '@hooks/customer/useTestCode'
import {TwDivLine, TwPgContentInner} from '@utils/tw-list-guide'
import {Column} from 'primereact/column'
import {ColumnGroup} from 'primereact/columngroup'

import {Row} from 'primereact/row'
import React from 'react'

function Page() {
  const {
    pageTitle,
    TestCodeDetailDlg,
    TestCodeUploadDlg,
    custCdNmDisplay,
    customerService,
    custCdNmAutoCompleteHandleChange,
    testCodeMappingColumn,
    testCodeMappingService,
    submitForm,
    handleInitializeSearch,
    searchParam,
    handleExcelDownload,
    selection,
    handleEdit,
    handleDelete,
    setSelection,
    handleRefreshReady,
    refreshTable,
    values,
    handleChange,
  } = useTestCode()

  const headerGroup = (
    <ColumnGroup>
      <Row>
        <Column colSpan={5} header='고객' headerClassName='!py-[3px]' />
        <Column colSpan={2} header='지놈' headerClassName='!py-[3px]' />
        <Column
          field='columns08'
          header='등록일자'
          headerClassName='!py-[3px]'
          rowSpan={2}
        />
        <Column
          field='columns09'
          header='등록자'
          headerClassName='!py-[3px]'
          rowSpan={2}
        />
        <Column
          field='columns10'
          header='수정일자'
          headerClassName='!py-[3px]'
          rowSpan={2}
        />
        <Column
          field='columns11'
          header='수정자'
          headerClassName='!py-[3px]'
          rowSpan={2}
        />
      </Row>
      <Row>
        <Column
          field='columns01'
          header='고객코드'
          headerClassName='!py-[3px]'
        />
        <Column field='columns02' header='고객명' headerClassName='!py-[3px]' />
        <Column
          field='columns03'
          header='검사코드'
          headerClassName='!py-[3px]'
        />
        <Column
          field='columns04'
          header='부속코드'
          headerClassName='!py-[3px]'
        />
        <Column
          field='columns05'
          header='검사항목명'
          headerClassName='!py-[3px]'
        />
        <Column
          field='columns06'
          header='검사코드'
          headerClassName='!py-[3px]'
        />
        <Column
          field='columns07'
          header='검사항목명'
          headerClassName='!py-[3px]'
        />
      </Row>
    </ColumnGroup>
  )

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow>
              <FormField label='고객코드/명'>
                <FormAutoInput
                  name='custCdNm'
                  value={custCdNmDisplay} // 노출값
                  onChange={custCdNmAutoCompleteHandleChange}
                  apiService={customerService.getCustCdNmAutoCompleteList}
                  searchParamKey='custCdNm'
                  displayField='custNm'
                  itemTemplate={item => `${item.custCd} - ${item.custNm}`}
                  placeholder='고객코드 또는 고객명 입력'
                />
              </FormField>
            </FormRow>
            <FormRow rowType='half'>
              <FormField label='고객검사코드'>
                <FormInput
                  name='custTstCd'
                  onChange={handleChange}
                  value={values.custTstCd}
                />
              </FormField>
              <FormField label='지놈검사코드'>
                <FormInput
                  name='tstCd'
                  onChange={handleChange}
                  value={values.tstCd}
                />
              </FormField>
            </FormRow>
            <FormRow rowType='half'>
              <FormField label='고객검사항목명'>
                <FormInput
                  name='custTstNm'
                  onChange={handleChange}
                  value={values.custTstNm}
                />
              </FormField>
              <FormField label='지놈검사항목명'>
                <FormInput
                  name='tstNm'
                  onChange={handleChange}
                  value={values.tstNm}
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
          {/* ApiDataTable s */}
          <ApiDataTableSWR
            api={testCodeMappingService.getTestCodeMappingPage}
            columns={testCodeMappingColumn}
            dataKey='custTstCdMpgId'
            params={searchParam}
            selection={selection}
            onSelectionChange={e => setSelection(e.value)}
            emptyMessage={customEmptyMessageThin()}
            selectionMode='single'
            headerColumnGroup={headerGroup}
            onRefreshReady={handleRefreshReady}
            topBtns={[
              { key: 'add', action: () => TestCodeDetailDlg.openDialog(), authorities: ['AU_CSM'] },
              {
                key: 'add',
                txt: '엑셀일괄등록',
                action: () => TestCodeUploadDlg.openDialog({ actions: { refresh: refreshTable } }),
                authorities: ['AU_CSM'],
              },
              { key: 'edit', action: handleEdit, authorities: ['AU_CSM'] },
              { key: 'del', action: handleDelete, authorities: ['AU_CSM'] },
              { key: 'excel', action: handleExcelDownload, authorities: ['AU_CSM'] },
            ]}
            isPaginator
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
