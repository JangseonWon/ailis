// ID - COMM_LOG_ACT
import { FormTerm } from '@/components'
import {
  cstmClmnRowIndex,
  customEmptyMessage,
} from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRow,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { tempDtData } from '@pages/temp/temp.constants'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'


function Page() {
  const pageTitle = '사용자 활동로그'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '부서코드',
      field: 'columns01',
      style: { width: '100px' },
    },
    {
      header: '부서명',
      field: 'columns02',
    },
    {
      header: '사용자아이디',
      field: 'columns03',
      style: { width: '100px' },
    },
    {
      header: '사용자명',
      field: 'columns04',
      style: { width: '100px' },
    },
    {
      header: '화면아이디',
      field: 'columns05',
    },
    {
      header: '화면명',
      field: 'columns06',
    },
    {
      header: '접속 IP',
      field: 'columns07',
    },
    {
      header: 'MAC Address',
      field: 'columns08',
    },
    {
      header: '사용일시',
      field: 'columns09',
    },
    {
      header: '이벤트 내용',
      field: 'columns10',
      style: { width: '100px' },
    },
    {
      header: '다운로드 파일명',
      field: 'columns11',
    },
    {
      header: 'Request Paramater',
      field: 'columns12',
    },
    {
      header: 'API URL',
      field: 'columns13',
      style: { width: '120px' },
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='half'>
              <FormField label='사용자명'>
                <FormInput />
              </FormField>
              <FormField label='접속일자'>
                <FormTerm />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='화면명'>
                <FormInput />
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
            apiData={tempDtData}
            columns={dtColumns}
            emptyMessage={customEmptyMessage()}
            isPaginator
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
