// ID - CUST_CUST_LIST
import {
  cstmClmnRowIndex,
  customEmptyMessage,
} from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  Form,
  FormAutoInput,
  FormDate,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
  StateToggleBtn,
} from '@components/index'
import { tempDtData } from '@pages/temp/temp.constants'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import {
  TwDivLine,
  TwPgContentInner,
  TwSearchConditionToggleWrap,
} from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect, useState } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation, useNavigate } from 'react-router-dom'

function Page() {
  const pageTitle = '고객관리'
  const { pathname } = useLocation()
  const dispatch = useDispatch()
  const navigate = useNavigate()

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const [isAccrdToggle, setIsAccrdToggle] = useState(false)

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '40px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '고객코드',
      field: 'columns01',
      style: { width: '100px' },
    },
    {
      header: '고객명',
      field: 'columns02',
    },
    {
      header: '영업소',
      field: 'columns03',
      style: { width: '100px' },
    },
    {
      header: '고객구분',
      field: 'columns04',
      style: { width: '100px' },
    },
    {
      header: '고객유형',
      field: 'columns05',
      style: { width: '100px' },
    },
    {
      header: '대표고객',
      field: 'columns06',
    },
    {
      header: '사업자번호',
      field: 'columns07',
      style: { width: '120px' },
    },
    {
      header: '요양기관번호',
      field: 'columns08',
      style: { width: '120px' },
    },
    {
      header: 'ERP코드',
      field: 'columns09',
      style: { width: '100px' },
    },
    {
      header: '담당사원',
      field: 'columns10',
    },
    {
      header: '고객상태',
      field: 'columns11',
      style: { width: '100px' },
    },
    {
      header: '등록일시',
      field: 'columns12',
      style: { width: '150px' },
    },
  ]

  return (
    <>
      <PageTitle pageTitle={pageTitle} />
      <PageContent type='list'>
        <TwPgContentInner>
          {/* SearchForm s */}
          <Form>
            <FormRow rowType='quarter'>
              <FormField label='영업소'>
                <FormSelect />
              </FormField>
              <FormField label='고객코드/명'>
                <FormAutoInput />
              </FormField>
              <FormField label='대표고객코드/명'>
                <FormAutoInput />
              </FormField>
              <FormField label='고객상태'>
                <FormSelect />
              </FormField>
            </FormRow>
            <FormRow
              dlClass='grid grid-cols-[10%_40%_10%_15%_10%_15%]'
              rowType='custom'
            >
              <FormField label='등록일자'>
                <FormDate />
                ~
                <FormDate />
              </FormField>
              <FormField label='담당사원'>
                <FormAutoInput />
              </FormField>
              <FormField label='고객구분'>
                <FormSelect />
              </FormField>
            </FormRow>
            {isAccrdToggle && (
              <>
                <FormRow rowType='quarter'>
                  <FormField label='종별등급'>
                    <FormSelect />
                  </FormField>
                  <FormField label='진료과목'>
                    <FormSelect />
                  </FormField>
                  <FormField label='사업자번호'>
                    <FormInput />
                  </FormField>
                  <FormField label='요양기관번호'>
                    <FormInput />
                  </FormField>
                </FormRow>
                <FormRow rowType='half'>
                  <FormField label='계약일'>
                    <FormDate />
                    ~
                    <FormDate />
                  </FormField>
                  <FormField label='계약종료일'>
                    <FormDate />
                    ~
                    <FormDate />
                  </FormField>
                </FormRow>
                <FormRow>
                  <FormField label='재계약월'>
                    <FormSelect className='max-w-[200px]' />
                  </FormField>
                </FormRow>
                <FormRow rowType='quarter'>
                  <FormField label='해외거래처여부'>
                    <FormSelect />
                  </FormField>
                  <FormField label='연구과제여부'>
                    <FormSelect />
                  </FormField>
                  <FormField label='SAP고객코드'>
                    <FormInput />
                  </FormField>
                  <FormField label='고객유형'>
                    <FormSelect />
                  </FormField>
                </FormRow>
              </>
            )}
          </Form>

          <SearchFormBtns />

          <TwSearchConditionToggleWrap>
            <StateToggleBtn
              handleClick={setIsAccrdToggle}
              isAccrdToggle={isAccrdToggle}
            />
          </TwSearchConditionToggleWrap>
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
                action: () => navigate(`/customer/CustomerDetail`),
              },
              { key: 'excel' },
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
