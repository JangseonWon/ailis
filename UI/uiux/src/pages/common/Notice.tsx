// ID - COMM_USER_NTCN
import {
  cstmClmnRowIndex,
  customDefaultYN,
  customEmptyMessage,
} from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRadioGroups,
  FormRow,
  FormTerm,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React from 'react'

function Page() {
  const pageTitle = '알림관리'

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '알림내용',
      field: 'columns01',
      style: { width: '1200px' },
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '등록자',
      field: 'columns02',
      style: { width: '100px' },
    },
    {
      header: '등록일시',
      field: 'columns03',
      style: { width: '200px' },
    },
    {
      header: '읽음',
      field: 'columns04',
      style: { width: '80px' },
      body: customDefaultYN,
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
              <FormField label='요청일'>
                <FormTerm />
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
            </FormRow>
            <FormRow>
              <FormField label='등록자'>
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
            dataKey='id'
            emptyMessage={customEmptyMessage()}
            selectionMode='checkbox'
            topBtns={[
              {
                key: 'add',
                txt: '읽음처리',
              },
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
