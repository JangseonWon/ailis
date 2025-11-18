// ID -
import {
  ApiDataTable,
  Form,
  FormBtns,
  FormCheckboxGroups,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  FormTextarea,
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
  const pageTitle = '검사 참조항목'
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
      header: '순서',
      field: 'columns03',
    },
    {
      header: '참조명',
      field: 'columns04',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '참조명 약어',
      field: 'columns05',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '참조명(영문)',
      field: 'columns06',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '참조명 약어(영문)',
      field: 'columns07',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '입력타입',
      field: 'columns08',
    },
    {
      header: '크기',
      field: 'columns09',
    },
    {
      header: '범위확인',
      field: 'columns10',
    },
    {
      header: '최소값',
      field: 'columns11',
    },
    {
      header: '최대값',
      field: 'columns12',
    },
    {
      header: '포맷',
      field: 'columns13',
    },
    {
      header: '기본값',
      field: 'columns14',
      bodyStyle: { textAlign: 'left' },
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
              <FormField label='참조그룹'>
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
            <FormRow
              dlClass='grid-cols-[10%_40%_10%_15%_10%_15%]'
              rowType='custom'
            >
              <FormField label='참조코드'>
                <FormInput />
              </FormField>
              <FormField label='분류'>
                <FormSelect />
              </FormField>
              <FormField label='정렬순서'>
                <FormInput />
              </FormField>
            </FormRow>
            <FormRow rowType='half'>
              <FormField label='참조명(한글)'>
                <FormInput />
              </FormField>
              <FormField label='참조명(영문)'>
                <FormInput />
              </FormField>
              <FormField label='참조약어(한글)'>
                <FormInput />
              </FormField>
              <FormField label='참조약어(영문)'>
                <FormInput />
              </FormField>
            </FormRow>
            <FormRow rowType='quarter'>
              <FormField label='입력형태'>
                <FormSelect />
              </FormField>
              <FormField label='입력길이'>
                <FormInput />
              </FormField>
              <FormField label='입력범위확인'>
                <FormInput />
                ~
                <FormInput />
                <FormCheckboxGroups inputData={[{ val: '1' }]} />
              </FormField>
              <FormField label='포맷'>
                <FormInput />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='기본값'>
                <FormTextarea rows={5} />
              </FormField>
            </FormRow>
          </Form>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
