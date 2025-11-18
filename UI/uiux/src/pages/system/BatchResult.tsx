// ID - COMM_BATCH_RSLT
import {
  cstmClmnRowIndex,
  customEmptyMessage,
} from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  Form,
  FormDlgSearch,
  FormField,
  FormRow,
  FormSelect,
  FormTerm,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { DialogType } from '@enums/common.enums'
import { tempDtData2 } from '@pages/temp/temp.constants'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'


function Page() {
  const pageTitle = '배치실행결과'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '40px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '작업명',
      field: 'columns01',
    },
    {
      header: '업무구분',
      field: 'columns02',
      style: { width: '180px' },
    },
    {
      header: '작업상태',
      field: 'columns03',
      style: { width: '120px' },
    },
    {
      header: '시작일시',
      field: 'columns04',
      style: { width: '150px' },
    },
    {
      header: '종료일시',
      field: 'columns05',
      style: { width: '150px' },
    },
    {
      header: '총 소요시간',
      field: 'columns06',
      style: { width: '150px' },
    },
    {
      header: '처리건수',
      field: 'columns07',
      style: { width: '100px' },
    },
  ]

  // 조건을 만족할경우 해당 테이블 row 색상변경
  const rowClassName = (data: any) =>
    data.columns03 === '오류' ? 'bg-grid-cell-bg-primary' : ''

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='담당자'>
                <FormDlgSearch dialogType={DialogType.UserSearchDlg} disabled />
              </FormField>
              <FormField label='업무구분'>
                <FormSelect />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='실행기간'>
                <FormTerm />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          {/* ApiDataTable s */}
          <ApiDataTable
            apiData={tempDtData2}
            columns={dtColumns}
            emptyMessage={customEmptyMessage()}
            rowClassName={rowClassName}
            isPaginator
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
