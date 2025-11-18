// ID - COMM_NOTI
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
  FormTerm,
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
import { Link, useLocation, useNavigate } from 'react-router-dom'


function Page() {
  const pageTitle = '공지사항관리'
  const { pathname } = useLocation()
  const dispatch = useDispatch()
  const navigate = useNavigate()

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const cstmClmnLink = (dtData: any) => {
    const tempLinkDetail = '/system/NoticeView'
    return (
      <Link className='text-primary' to={tempLinkDetail}>
        {dtData.columns03}
      </Link>
    )
  }

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '40px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '공지유형',
      field: 'columns01',
      style: { width: '120px' },
    },
    {
      header: '제목',
      field: 'columns02',
      bodyStyle: { textAlign: 'left' },
      body: cstmClmnLink,
    },
    {
      header: '게시여부',
      field: 'columns03',
      style: { width: '100px' },
    },
    {
      header: '등록부서',
      field: 'columns04',
      style: { width: '200px' },
    },
    {
      header: '등록일시',
      field: 'columns05',
      style: { width: '150px' },
    },
    {
      header: '등록자',
      field: 'columns06',
      style: { width: '100px' },
    },
    {
      header: '조회수',
      field: 'columns07',
      style: { width: '125px' },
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
              <FormField label='공지유형'>
                <FormInput />
              </FormField>
              <FormField label='등록일자'>
                <FormTerm />
              </FormField>
              <FormField label='등록자'>
                <FormInput />
              </FormField>
              <FormField label='제목'>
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
            topBtns={[
              { key: 'add', action: () => navigate(`/system/NoticeDetail`) },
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
