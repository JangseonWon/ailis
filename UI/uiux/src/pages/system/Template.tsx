// ID - COMM_TMPL
import {
  cstmClmnRowIndex,
  customEmptyMessage,
} from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  ContentTitle,
  Form,
  FormBtns,
  FormEditor,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageSubTitle,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { tempDtData } from '@pages/temp/temp.constants'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '메일/SMS 템플릿 관리'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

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
      header: '템플릿 유형',
      field: 'columns01',
      style: { width: '80px' },
    },
    {
      header: '템플릿명',
      field: 'columns02',
    },
    {
      header: '사용여부',
      field: 'columns03',
      style: { width: '60px' },
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      header: '치환문자',
      field: 'columns01',
      style: { width: '100px' },
    },
    {
      header: '치환문자예약어',
      field: 'columns02',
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
              <FormField label='템플릿 유형'>
                <FormSelect />
              </FormField>
              <FormField label='사용여부'>
                <FormSelect />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='실행기간'>
                <FormInput />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='w-full gap-x-8 md:grid md:grid-cols-[400px_1fr]'>
            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns}
              emptyMessage={customEmptyMessage()}
              topBtns={[
                {
                  key: 'add',
                },
                { key: 'del' },
              ]}
              isPaginator
            />
            {/* ApiDataTable e */}

            <div className='space-y-4'>
              <div className='flex items-end justify-between'>
                <PageSubTitle>템플릿 설정</PageSubTitle>
                <FormBtns btnsList={[{ key: 'save' }]} />
              </div>
              <div className='h-[1px] w-full bg-grid-brd' />
              <div className='grid grid-cols-[1fr_260px] gap-x-4'>
                <div className='space-y-4'>
                  <ContentTitle>템플릿 내용</ContentTitle>
                  <Form>
                    <FormRow
                      dlClass='grid grid-cols-[20%_30%_20%_30%]'
                      rowType='custom'
                    >
                      <FormField label='템플릿유형' required>
                        <FormSelect />
                      </FormField>
                      <FormField label='사용여부' required>
                        <FormSelect />
                      </FormField>
                    </FormRow>
                    <FormRow
                      dlClass='grid grid-cols-[20%_80%]'
                      rowType='custom'
                    >
                      <FormField label='템플릿명' required>
                        <FormInput />
                      </FormField>
                      <FormField label='내용' required>
                        <FormEditor />
                      </FormField>
                    </FormRow>
                  </Form>
                </div>
                <div className='space-y-4'>
                  <ContentTitle>치환문자목록</ContentTitle>
                  {/* ApiDataTable s */}
                  <ApiDataTable
                    apiData={tempDtData}
                    columns={dtColumns2}
                    emptyMessage={customEmptyMessage()}
                    scrollHeight='380px'
                    isHideTotal
                  />
                  {/* ApiDataTable e */}
                </div>
              </div>
            </div>
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
