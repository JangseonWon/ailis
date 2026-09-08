// ID - CUST_ESTIMATE_REG
import { FormInput } from '@/components'
import estimateService from '@/core/services/bill/estimate.service'
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormDate,
  FormField,
  FormRow,
  FormSelect,
  FormTextarea,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { DataTableTopBtn } from '@components/shared/datatable/DataTableTopBtns'
import { useEstimate } from '@hooks/bill/useEstimate'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwGridBox, TwPgContentInner } from '@utils/tw-list-guide'
import { Column } from 'primereact/column'
import { ColumnGroup } from 'primereact/columngroup'
import { Row } from 'primereact/row'
import React, { useEffect, useMemo, useState } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '견적서 및 거래명세서'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])
  const {
    dtColumns,
    dtColumns2,
    emptyMessage,
    listTopBtns,
    handleSearch,
    searchForm,
    mergedSearchParam,
    handleResetSearch,
    handleSelectionChange,
    handleSelectChange,
    handleModifiedRows,
    selectedEstimate,
    formik,
    docTypeOptions,
    deptOption,
    estimateDetail,
    estimateDetailTotals,
    estimateListTotals,
    handleListValueChange,
  } = useEstimate()
  const listFooterGroup = (
    <ColumnGroup>
      <Row>
        <Column colSpan={4} />
        <Column
          footer={estimateListTotals.totalAmt.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column
          footer={estimateListTotals.totalSupval.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column
          footer={estimateListTotals.totalAddtax.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
        />
        <Column colSpan={4} />
      </Row>
    </ColumnGroup>
  )

  const detailFooterGroup = (
    <ColumnGroup>
      <Row>
        <Column colSpan={4} />
        <Column
          footer={estimateDetailTotals.supval.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
          style={{ minWidth: '130px' }}
        />
        <Column
          footer={estimateDetailTotals.addtax.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
          style={{ minWidth: '120px' }}
        />
        <Column
          footer={estimateDetailTotals.demandCharge.toLocaleString()}
          footerStyle={{ textAlign: 'right' }}
          style={{ minWidth: '130px' }}
        />
      </Row>
    </ColumnGroup>
  )

  const detailTopBtns: DataTableTopBtn[] = useMemo(
    () => [
      { key: 'add', txt: '항목추가', authorities: ['AU_INS'] },
      { key: 'del', txt: '항목삭제', authorities: ['AU_INS'] },
      {
        key: 'save',
        txt: '저장',
        action: modifiedRows => {
          handleModifiedRows(modifiedRows)
        },
        authorities: ['AU_INS'],
      },
    ],
    [formik, selectedEstimate]
  )
  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='등록일자'>
                <FormDate
                  name={'startDt'}
                  value={
                    searchForm.values.startDt
                      ? new Date(searchForm.values.startDt)
                      : new Date()
                  }
                  onChange={searchForm.handleChange}
                />
                ~
                <FormDate
                  name={'endDt'}
                  value={
                    searchForm.values.endDt
                      ? new Date(searchForm.values.endDt)
                      : new Date()
                  }
                  onChange={searchForm.handleChange}
                />
              </FormField>
              <FormField label='수신'>
                <FormInput
                  name={'receiver'}
                  value={searchForm.values.receiver}
                  onChange={searchForm.handleChange}
                />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='참조'>
                <FormInput
                  name={'reference'}
                  value={searchForm.values.reference}
                  onChange={searchForm.handleChange}
                />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns
            submitForm={handleSearch}
            initialize={handleResetSearch}
          />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='grid grid-cols-[60%_1fr] gap-8'>
            <TwGridBox>
              {/* ApiDataTable s */}
              <ApiDataTable
                api={estimateService.getEstimateList}
                columns={dtColumns}
                title='목록'
                isHideTotal
                emptyMessage={emptyMessage}
                dataKey={'estimateId'}
                params={mergedSearchParam}
                paginator={true}
                selection={selectedEstimate}
                onSelectionChange={handleSelectionChange}
                selectionMode={'single'}
                scrollable
                scrollHeight={'700px'}
                footerColumnGroup={listFooterGroup}
                onValueChange={handleListValueChange}
              />
              {/* ApiDataTable e */}
            </TwGridBox>

            <TwGridBox>
              <div className='flex items-end justify-between'>
                <PageSubTitle>상세정보</PageSubTitle>
                <FormBtns btnsList={listTopBtns} />
              </div>
              <Form>
                <FormRow dlClass='grid-cols-[100px_1fr]' rowType='custom'>
                  <FormField label='문서유형' required>
                    <FormSelect
                      options={docTypeOptions}
                      name={'docType'}
                      value={formik.values.docType}
                      optionLabel='label'
                      optionValue='value'
                      onBlur={formik.handleBlur}
                      onChange={handleSelectChange('docType')}
                    />
                  </FormField>
                  <FormField label='등록일자' required>
                    <FormDate
                      name={'regDt'}
                      value={
                        formik.values.regDt
                          ? new Date(formik.values.regDt)
                          : new Date()
                      }
                      // onChange={handleDateChange('regDt')}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='제목' required>
                    <FormInput
                      name={'title'}
                      value={formik.values.title}
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='수신'>
                    <FormInput
                      name={'receiver'}
                      value={formik.values.receiver}
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='참조'>
                    <FormInput
                      name={'reference'}
                      value={formik.values.reference}
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='작성자'>
                    <FormInput
                      name={'writerEmpNo'}
                      value={formik.values.writerEmpNo}
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='부서'>
                    <FormSelect
                      name={'deptCd'}
                      value={formik.values.deptCd}
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                      options={deptOption}
                      optionValue={'value'}
                      optionLabel={'label'}
                    />
                  </FormField>
                  <FormField label='비고'>
                    <FormTextarea
                      rows={3}
                      name={'remark'}
                      value={formik.values.remark}
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                  <FormField label='특이사항'>
                    <FormTextarea
                      rows={3}
                      name={'note'}
                      value={formik.values.note}
                      onBlur={formik.handleBlur}
                      onChange={formik.handleChange}
                    />
                  </FormField>
                </FormRow>
              </Form>
              {/* ApiDataTable s */}
              <ApiDataTable
                apiData={estimateDetail}
                columns={dtColumns2}
                scrollHeight='230px'
                topBtns={detailTopBtns}
                isHideTotal
                emptyMessage={emptyMessage}
                dataKey={'uniqueKey'}
                buttonType={'datatable'}
                footerColumnGroup={detailFooterGroup}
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
