// ID - COMM_USER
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
  FormSelect,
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
import { useLocation, useNavigate } from 'react-router-dom'


function Page() {
  const pageTitle = '사용자 관리'
  const { pathname } = useLocation()
  const dispatch = useDispatch()
  const navigate = useNavigate()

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
      header: '사용자 아이디 ',
      field: 'columns01',
      style: { width: '150px' },
    },
    {
      header: '사용자명',
      field: 'columns02',
      style: { width: '150px' },
    },
    {
      header: '부서명',
      field: 'columns03',
      style: { width: '250px' },
    },
    {
      header: '직급',
      field: 'columns04',
      style: { width: '150px' },
    },
    {
      header: '이메일',
      field: 'columns05',
      style: { width: '350px' },
    },
    {
      header: '휴대폰 번호',
      field: 'columns06',
      style: { width: '250px' },
    },
    {
      header: '직원구분',
      field: 'columns07',
      style: { width: '150px' },
    },
    {
      header: '로그인 가능 여부',
      field: 'columns08',
      style: { width: '130px' },
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow>
              <FormField label='검색어'>
                <div className='min-w-[130px]'>
                  <FormSelect />
                </div>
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
            selectionMode='single'
            topBtns={[
              {
                key: 'add',
                action: () => {
                  navigate(`/system/UserDetail`)
                },
              },
            ]}
            scrollable
            onSelectionChange={() => {
              navigate(`/system/UserDetail`)
            }}
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
