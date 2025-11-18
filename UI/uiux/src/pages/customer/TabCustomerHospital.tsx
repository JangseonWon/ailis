// ID - CUST_HOSP_INFO_VIEW
import { cstmClmnRowIndex } from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  Form,
  FormField,
  FormRow,
  FormText,
  LinkBtn,
  PageFormBtns,
  PageSubTitle,
} from '@components/index'
import { tempDtData } from '@pages/temp/temp.constants'
import { TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React from 'react'
import { useNavigate } from 'react-router-dom'

function Page() {
  const navigate = useNavigate()

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '40px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '장비코드',
      field: 'columns01',
      style: { width: '200px' },
    },
    {
      header: '장비명',
      field: 'columns02',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '장비수',
      field: 'columns03',
      style: { width: '120px' },
    },
    {
      header: '등록일시',
      field: 'columns04',
      style: { width: '160px' },
    },
    {
      header: '비고',
      field: 'columns05',
      style: { width: '300px' },
      bodyStyle: { textAlign: 'left' },
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '40px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '진료과목코드',
      field: 'columns01',
      style: { width: '200px' },
    },
    {
      header: '진료과목명',
      field: 'columns02',
      bodyStyle: { textAlign: 'left' },
    },
    {
      header: '전문의 수',
      field: 'columns03',
      style: { width: '160px' },
    },
    {
      header: '선택진료 의사 수',
      field: 'columns04',
      style: { width: '120px' },
    },
    {
      header: '등록일시',
      field: 'columns05',
      style: { width: '160px' },
    },
    {
      header: '비고',
      field: 'columns06',
      style: { width: '300px' },
      bodyStyle: { textAlign: 'left' },
    },
  ]

  return (
    <div className='space-y-8'>
      <TwPgContentInner>
        <PageSubTitle>요양기관 정보</PageSubTitle>
        <Form>
          <FormRow rowType='half'>
            <FormField label='요양기관명'>
              <FormText>가나다라요양원</FormText>
            </FormField>
            <FormField label='종별코드'>
              <FormText>병원</FormText>
            </FormField>
            <FormField label='설립구분명'>
              <FormText>설립구분명</FormText>
            </FormField>
            <FormField label='시도명'>
              <FormText>시도명</FormText>
            </FormField>
            <FormField label='시구군명'>
              <FormText>시구군명</FormText>
            </FormField>
            <FormField label='읍면동'>
              <FormText>강선동</FormText>
            </FormField>
          </FormRow>
          <FormRow>
            <FormField label='주소'>
              <FormText>12345 서울 종로구 서대문로 1234</FormText>
            </FormField>
          </FormRow>
          <FormRow rowType='half'>
            <FormField label='전화번호'>
              <FormText>02-1234-5678</FormText>
            </FormField>
            <FormField label='홈페이지 URL'>
              <FormText>
                <LinkBtn path='https://www.sdjlfdkajf.co.kr' />
              </FormText>
            </FormField>
            <FormField label='개원일자'>
              <FormText>2005-06-23</FormText>
            </FormField>
            <FormField label='폐원일자'>
              <FormText>-</FormText>
            </FormField>
            <FormField label='의사수'>
              <FormText>20</FormText>
            </FormField>
            <FormField label='병상수'>
              <FormText>80</FormText>
            </FormField>
            <FormField label='지도좌표'>
              <FormText>41.40338, 2.17403</FormText>
            </FormField>
            <FormField label='등록일시'>
              <FormText>2025-01-03 12:33:12</FormText>
            </FormField>
          </FormRow>
        </Form>
      </TwPgContentInner>

      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData}
          columns={dtColumns}
          scrollHeight='230px'
          title='장비정보'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      <TwPgContentInner>
        {/* ApiDataTable s */}
        <ApiDataTable
          apiData={tempDtData}
          columns={dtColumns2}
          scrollHeight='230px'
          title='진료과목'
          isHideTotal
          scrollable
        />
        {/* ApiDataTable e */}
      </TwPgContentInner>

      {/* PageFormBtns s */}
      <PageFormBtns
        btnsList={[
          {
            key: 'cancel',
            txt: '목록',
            action: () => navigate(`/customer/Customer`),
          },
        ]}
      />
      {/* PageFormBtns e */}
    </div>
  )
}

export default Page
