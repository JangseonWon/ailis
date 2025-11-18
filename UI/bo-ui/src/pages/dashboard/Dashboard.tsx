import { FormTerm } from '@/components'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormSelect,
  FormSelectBtns,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import {
  cstmClmnRowIndex,
  customEmptyMessage,
} from '@components/shared/datatable/customTemplate'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React from 'react'

function Page() {
  const pageTitle = '샘플페이지'

  const dtColumns: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '계약구분',
      field: 'columns01',
      style: { width: '130px' },
    },
    {
      header: '계약상태',
      field: 'columns02',
      style: { width: '100px' },
    },
    {
      header: '종별구분',
      field: 'columns03',
      style: { width: '180px' },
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
              <FormField label='검색어'>
                <FormSelect />
                <FormInput />
              </FormField>
              <FormField label='퇴사여부'>
                <FormSelect />
              </FormField>
              <FormField label='읽음여부'>
                <FormRadioGroups
                  defaultValue='3'
                  inputData={[
                    { val: '1', txt: '전체' },
                    { val: '2', txt: '읽음' },
                    { val: '3', txt: '읽지않음' },
                  ]}
                  name='radio01'
                />
              </FormField>
              <FormField label='요청일'>
                <FormTerm
                  startName={''}
                  endName={''}
                  startValue={undefined}
                  endValue={undefined}
                  onChange={function (e: {
                    target: { name: string; value: string | undefined }
                  }): void {
                    throw new Error('Function not implemented.')
                  }}
                />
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
            dataKey='id'
            emptyMessage={customEmptyMessage()}
            selectionMode='checkbox'
            title='경영관리부분'
            isPaginator
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
