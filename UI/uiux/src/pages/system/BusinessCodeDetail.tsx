// ID - COMM_BZ_STND
import {
  cstmClmnRowIndex,
  customDefaultCheck,
  customDefaultInput,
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
import { tempDtData3 } from '@pages/temp/temp.constants'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '검사방법'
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
      header: '검사방법코드',
      field: 'columns01',
      style: { width: '300px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '검사방법명',
      field: 'columns02',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '사용여부',
      field: 'columns03',
      style: { width: '100px' },
      body: customDefaultCheck,
    },
    {
      header: '등록일시',
      field: 'columns04',
      style: { width: '200px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '등록자',
      field: 'columns05',
      style: { width: '100px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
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
              <FormField label='검사방법코드'>
                <FormInput />
              </FormField>
              <FormField label='검사방법명'>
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
            apiData={tempDtData3}
            columns={dtColumns}
            emptyMessage={customEmptyMessage()}
            topBtns={[{ key: 'add', txt: '+ 행 추가' }, { key: 'save' }]}
            isPaginator
            scrollable
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
