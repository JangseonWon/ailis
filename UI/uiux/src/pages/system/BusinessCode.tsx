// ID - COMM_BIZCODE
import {
  cstmClmnRowIndex,
  customDefaultCheck,
  customDefaultInput,
  customDefaultSelect,
  customEmptyMessage,
} from '@components/datatable/customTemplate'
import {
  ApiDataTable,
  Form,
  FormField,
  FormInput,
  FormRow,
  FormSelect,
  PageContent,
  PageTitle,
  SearchFormBtns,
} from '@components/index'
import { TempData } from '@pages/temp/temp.constants'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'

function Page() {
  const pageTitle = '업무기준 코드관리'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const tempDtData = {
    getData(): TempData[] {
      return [
        {
          id: '1000',
          columns01: '',
          columns02: '',
          columns03: '',
          columns04: '',
          columns05: '',
          columns06: '',
          columns07: '',
          columns08: '',
          columns09: '',
        },
        {
          id: '1001',
          columns01: '데이터 01',
          columns02: '데이터 02',
          columns03: '데이터 03',
          columns04: '데이터 04',
          columns05: '데이터 05',
          columns06: '데이터 06',
          columns07: '데이터 07',
          columns08: '데이터 08',
          columns09: '데이터 09',
        },
        {
          id: '1002',
          columns01: '데이터 01',
          columns02: '데이터 02',
          columns03: '데이터 03',
          columns04: '데이터 04',
          columns05: '데이터 05',
          columns06: '데이터 06',
          columns07: '데이터 07',
          columns08: '데이터 08',
          columns09: '데이터 09',
        },
      ]
    },
    getDtData() {
      // eslint-disable-next-line react/no-this-in-sfc
      return Promise.resolve(this.getData().slice(0, 20))
    },
  }

  const dtColumns: ColumnProps[] = [
    {
      header: 'NO',
      style: { width: '36px' },
      body: cstmClmnRowIndex,
    },
    {
      header: '업무구분',
      field: 'columns01',
      style: { width: '100px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '분류코드',
      field: 'columns02',
      style: { width: '100px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '코드명',
      field: 'columns03',
      style: { width: '100px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '설명',
      field: 'columns04',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '사용여부',
      field: 'columns05',
      style: { width: '60px' },
      body: customDefaultCheck,
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      header: '',
      style: { width: '36px' },
      bodyClassName: 'bg-layout-bg',
      body: cstmClmnRowIndex,
    },
    {
      header: '컬럼제목',
      field: 'columns01',
      style: { width: '200px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: 'type',
      field: 'columns02',
      style: { width: '120px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultSelect,
    },
    {
      header: 'size',
      field: 'columns03',
      style: { width: '100px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '사용여부',
      field: 'columns04',
      style: { width: '80px' },
      body: customDefaultCheck,
    },
    {
      header: '필수여부',
      field: 'columns05',
      style: { width: '80px' },
      body: customDefaultCheck,
    },
    {
      header: '검색여부',
      field: 'columns06',
      style: { width: '80px' },
      body: customDefaultCheck,
    },
    {
      header: '정렬순서',
      field: 'columns07',
      style: { width: '80px' },
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultInput,
    },
    {
      header: '기준정보',
      field: 'columns08',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultSelect,
    },
    {
      header: '분류코드',
      field: 'columns09',
      bodyStyle: { paddingTop: '4px', paddingBottom: '4px' },
      body: customDefaultSelect,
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
              <FormField label='업무구분'>
                <FormSelect />
                <FormInput />
              </FormField>
              <FormField label='사용여부'>
                <FormSelect />
              </FormField>
            </FormRow>
            <FormRow>
              <FormField label='검색어'>
                <FormInput />
              </FormField>
            </FormRow>
          </Form>

          <SearchFormBtns />
          {/* SearchForm e */}
        </TwPgContentInner>

        <TwDivLine />

        <TwPgContentInner>
          <div className='w-full gap-x-8 md:grid md:grid-cols-[560px_1fr]'>
            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns}
              emptyMessage={customEmptyMessage()}
              selectionMode='single'
              topBtns={[
                { key: 'add', txt: '+ 행 추가' },
                { key: 'save' },
                { key: 'edit' },
              ]}
              scrollable
            />
            {/* ApiDataTable e */}

            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns2}
              emptyMessage={customEmptyMessage()}
              title='업무기준 컬럼관리'
              topBtns={[
                { key: 'add', txt: '+ 행 추가' },
                { key: 'save' },
                { key: 'edit' },
              ]}
              isHideTotal
              scrollable
            />
            {/* ApiDataTable e */}
          </div>
        </TwPgContentInner>
      </PageContent>
    </>
  )
}

export default Page
