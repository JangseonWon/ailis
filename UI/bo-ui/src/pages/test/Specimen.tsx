// ID -
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { customEmptyMessage } from '@components/shared/datatable/customTemplate'
import { tempDtData } from '@pages/temp/temp.constants'
import { usePageHistoryStore } from '@store/usePageHistoryStore'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '검체'
  const { pathname } = useLocation()
  const { pageHistoryUpdate } = usePageHistoryStore()

  useEffect(() => {
    pageHistoryUpdate({ pageTitle, pathname })
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: '코드',
      field: 'columns01',
    },
    {
      header: '분류',
      field: 'columns02',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '검체명',
      field: 'columns03',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '검체명(영문)',
      field: 'columns04',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '채취량',
      field: 'columns05',
    },
    {
      header: '채취량(영문)',
      field: 'columns06',
    },
    {
      header: '보관',
      field: 'columns07',
    },
    {
      header: '보관(영문)',
      field: 'columns08',
    },
    {
      header: '안정성',
      field: 'columns09',
    },
    {
      header: '안정성(영문)',
      field: 'columns10',
    },
    {
      header: '주의사항',
      field: 'columns11',
    },
    {
      header: '주의사항(영문)',
      field: 'columns12',
    },
    {
      header: '참고',
      field: 'columns13',
    },
    {
      header: '참고(영문)',
      field: 'columns14',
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
              <FormField label='검체명'>
                <FormInput />
              </FormField>
              <FormField label='분류'>
                <FormSelect />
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
            scrollHeight='440px'
            topBtns={[{ key: 'add' }, { key: 'del' }]}
            isHideTotal
          />
          {/* ApiDataTable e */}
          <div className='flex justify-end'>
            <FormBtns btnsList={[{ key: 'save' }]} />
          </div>
          <Form>
            <FormRow rowType='half'>
              <FormField label='검체코드'>
                <FormInput />
              </FormField>
              <FormField label='분류'>
                <FormSelect />
              </FormField>
              <FormField label='검체명(한글)'>
                <FormInput />
              </FormField>
              <FormField label='검체명(영문)'>
                <FormInput />
              </FormField>
              <FormField label='채취량(한글)'>
                <FormInput />
              </FormField>
              <FormField label='채취량(영문)'>
                <FormInput />
              </FormField>
              <FormField label='보관방법(한글)'>
                <FormInput />
              </FormField>
              <FormField label='보관방법(영문)'>
                <FormInput />
              </FormField>
              <FormField label='안전성(한글)'>
                <FormInput />
              </FormField>
              <FormField label='안전성(영문)'>
                <FormInput />
              </FormField>
              <FormField label='주의사항(한글)'>
                <FormInput />
              </FormField>
              <FormField label='주의사항(영문)'>
                <FormInput />
              </FormField>
              <FormField label='참고사항(한글)'>
                <FormInput />
              </FormField>
              <FormField label='참고사항(영문)'>
                <FormInput />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
