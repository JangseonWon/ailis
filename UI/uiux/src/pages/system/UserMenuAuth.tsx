// ID - COMM_AUTH_MENU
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
  const pageTitle = '사용자 메뉴 권한 조회'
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
      header: '사용자아이디',
      field: 'columns01',
      style: { width: '100px' },
    },
    {
      header: '사용자명',
      field: 'columns02',
      style: { width: '100px' },
    },
    {
      header: '직급',
      field: 'columns03',
      style: { width: '100px' },
    },
    {
      header: '부서명',
      field: 'columns04',
      style: { width: '180px' },
    },
    {
      header: '프로그램아이디',
      field: 'columns05',
    },
    {
      header: '프로그램명',
      field: 'columns06',
    },
    {
      header: '메뉴명',
      field: 'columns07',
    },
    {
      header: '역할명',
      field: 'columns08',
    },
    {
      header: '등록자',
      field: 'columns09',
      style: { width: '100px' },
    },
    {
      header: '등록일시',
      field: 'columns10',
      style: { width: '150px' },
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
              <FormField label='메뉴명'>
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
