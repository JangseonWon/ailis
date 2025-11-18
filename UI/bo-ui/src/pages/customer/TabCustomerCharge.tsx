// ID - CUST_CHARGE_INFO_VIEW
import {
  ApiDataTable,
  Form,
  FormDate,
  FormDlgSearch,
  FormField,
  FormRow,
  PageFormBtns,
  SearchFormBtns,
} from '@components/index'
import { cstmClmnRowIndex } from '@components/shared/datatable/customTemplate'
import { DialogType } from '@enums/shared/common.enums'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import { CustResponse } from '@/core/dto/customer/customer.dto'
import React from 'react'
import { useNavigate } from 'react-router-dom'

interface Props {
  customerData: CustResponse | null
}

function Page({ customerData }: Props) {
  const navigate = useNavigate()

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '40px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '적용시작일',
      field: 'columns01',
      style: { width: '120px' },
    },
    {
      header: '적용종료일',
      field: 'columns02',
      style: { width: '120px' },
    },
    {
      header: '검사코드',
      field: 'columns03',
    },
    {
      header: '통화코드',
      field: 'columns04',
    },
    {
      header: '보험수가',
      field: 'columns05',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '특별수가',
      field: 'columns06',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '공급가액',
      field: 'columns07',
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '부가세',
      field: 'columns08',
      style: { width: '100px' },
      bodyStyle: { textAlign: 'right' },
    },
    {
      header: '결재상신자',
      field: 'columns09',
      style: { width: '100px' },
    },
    {
      header: '결재상신일',
      field: 'columns10',
      style: { width: '120px' },
    },
    {
      header: '결재상태',
      field: 'columns11',
      style: { width: '80px' },
    },
    {
      header: '결재완료일',
      field: 'columns12',
      style: { width: '120px' },
    },
    {
      header: '등록자',
      field: 'columns13',
      style: { width: '100px' },
    },
    {
      header: '등록일',
      field: 'columns14',
      style: { width: '120px' },
    },
  ]

  return (
    <div className='space-y-4'>
      <TwPgContentInner>
        {/* SearchForm s */}
        <Form>
          <FormRow rowType='half'>
            <FormField label='검사코드'>
              <FormDlgSearch dialogType={DialogType.TestSearchDlg} readOnly />
            </FormField>
            <FormField label='조회기준일'>
              <FormDate />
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
          title='수가정보'
          isHideTotal
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      {/* PageFormBtns s */}
      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            txt: '목록',
            action: () => navigate(`/Customer`),
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page
