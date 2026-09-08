// ID - CUST_DAY_SALES_VIEW
import { FormAutoInput, FormCheckboxGroups } from '@/components'
import {
  ApiDataTable,
  Form,
  FormDate,
  FormField,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React from 'react'

function Page() {
  const pageTitle = '매출조회'

  const dtColumns: ColumnProps[] = [
    {
      header: '의뢰일자',
      field: 'columns01',
    },
    {
      header: '지점',
      field: 'columns02',
    },
    {
      header: '영업소',
      field: 'columns03',
    },
    {
      header: '고객코드',
      field: 'columns04',
    },
    {
      header: '고객명',
      field: 'columns05',
    },
    {
      header: '검사코드',
      field: 'columns06',
    },
    {
      header: '검사명',
      field: 'columns07',
    },
    {
      header: '매출액',
      field: 'columns08',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '시검(매출)',
      field: 'columns09',
      bodyStyle: { textAlign: 'right' },
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow
              dlClass='grid grid-cols-[10%_40%_10%_15%_10%_15%]'
              rowType='custom'
            >
              <FormField label='조회기간'>
                <FormDate />
                ~
                <FormDate />
              </FormField>
              <FormField label='직접거래처'>
                <FormAutoInput />
              </FormField>
              <FormField label='영업소'>
                <FormSelect />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='선택'>
                <FormCheckboxGroups
                  inputData={[
                    { val: '1', txt: '일자별' },
                    { val: '2', txt: '영업소별' },
                    { val: '3', txt: '고객별' },
                    { val: '4', txt: '검사항목별' },
                  ]}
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
            title='매출조회'
            topBtns={[{ key: 'excel' }]}
            isHideTotal
          />
          {/* ApiDataTable e */}
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
