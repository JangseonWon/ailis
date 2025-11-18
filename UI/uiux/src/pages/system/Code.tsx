// ID - COMM_SYSCODE
import { customEmptyMessage } from '@components/datatable/customTemplate'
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
import { DialogType } from '@enums/common.enums'
import useDialog from '@hooks/useDialog'
import { tempDtData } from '@pages/temp/temp.constants'
import { pageHistoryUpdate } from '@store/slices/pageHistoryStore.slice'
import { TwDivLine, TwPgContentInner } from '@utils/tw-list-guide'
import { ColumnProps } from 'primereact/column'
import React, { useEffect } from 'react'
import { useDispatch } from 'react-redux'
import { useLocation } from 'react-router-dom'


function Page() {
  const pageTitle = '시스템코드관리'
  const { pathname } = useLocation()
  const dispatch = useDispatch()

  const CodeDetailDlg = useDialog(DialogType.CodeDetailDlg)

  useEffect(() => {
    dispatch(pageHistoryUpdate({ pageTitle, pathname }))
  }, [pathname])

  const dtColumns: ColumnProps[] = [
    {
      header: '업무구분',
      field: 'columns01',
      style: { width: '100px' },
    },
    {
      header: '분류코드',
      field: 'columns02',
      style: { width: '120px' },
    },
    {
      header: '분류코드명',
      field: 'columns03',
      style: { width: '120px' },
    },
    {
      header: '사용여부',
      field: 'columns04',
      style: { width: '60px' },
    },
  ]

  const dtColumns2: ColumnProps[] = [
    {
      selectionMode: 'multiple',
      style: { width: '36px' },
    },
    {
      header: '코드',
      field: 'columns01',
    },
    {
      header: '코드명',
      field: 'columns02',
    },
    {
      header: '코드약어명',
      field: 'columns03',
    },
    {
      header: '영문코드명',
      field: 'columns04',
    },
    {
      header: '영문코드약어명',
      field: 'columns05',
    },
    {
      header: '상위코드',
      field: 'columns06',
    },
    {
      header: '정렬순서',
      field: 'columns06',
    },
    {
      header: '사용여부',
      field: 'columns07',
    },
    {
      header: 'etc1',
      field: 'columns08',
    },
    {
      header: 'etc2',
      field: 'columns09',
    },
    {
      header: 'etc3',
      field: 'columns10',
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
          <div className='w-full gap-x-8 md:grid md:grid-cols-[400px_minmax(300px,1fr)]'>
            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns}
              emptyMessage={customEmptyMessage()}
              selectionMode='single'
              title='분류코드'
              topBtns={[{ key: 'add', txt: '+ 행 추가' }, { key: 'save' }]}
              isPaginator
              scrollable
            />
            {/* ApiDataTable e */}

            {/* ApiDataTable s */}
            <ApiDataTable
              apiData={tempDtData}
              columns={dtColumns2}
              emptyMessage={customEmptyMessage()}
              selectionMode='single'
              title='시스템코드'
              topBtns={[
                {
                  key: 'add',
                  action: () => {
                    CodeDetailDlg.openDialog({
                      dialogKind: 'create',
                    })
                  },
                },
                { key: 'edit' },
              ]}
              isHideTotal
              isPaginator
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
